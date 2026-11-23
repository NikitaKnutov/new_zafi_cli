# Entity Isolation from Controllers Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Remove all JPA entity objects from API controllers by introducing `EmployeePrincipalDto` in SecurityContext, moving assembler calls into services, and adding `AttachmentDto` + MapStruct.

**Architecture:** Services accept `EmployeePrincipalDto` instead of `Employee` for principal-based filtering; assemblers are injected into services and return Resource DTOs directly; `AuditorAware` is updated to load `Employee` by ID from the DTO principal.

**Tech Stack:** Spring Boot 2.1.1, MapStruct 1.5.5.Final, Lombok 1.18.28, QueryDSL JPA, Spring HATEOAS, Spring Security, JUnit 5, Mockito

---

## File Map

### New files
| File | Responsibility |
|------|---------------|
| `src/main/java/kg/addtech/brokersclient/dto/security/EmployeePrincipalDto.java` | UserDetails DTO in SecurityContext; includes `hasRole()` helper |
| `src/main/java/kg/addtech/brokersclient/dto/AttachmentDto.java` | Simple DTO for Attachment metadata |
| `src/main/java/kg/addtech/brokersclient/mapper/AttachmentMapper.java` | MapStruct mapper: `Attachment → AttachmentDto` |

### Modified files
| File | Change |
|------|--------|
| `pom.xml` | Add MapStruct dependency + annotation processor |
| `service/security/AppUserDetailsService.java` | Build and return `EmployeePrincipalDto` |
| `configuration/ApplicationConfiguration.java` | Fix `AuditorAware` for `EmployeePrincipalDto` principal |
| `service/AttachmentService.java` | `findByUid` returns `AttachmentDto`; add `findById` |
| `controller/api/AttachmentControllerApi.java` | Use `AttachmentDto`; `@PathVariable Long id` |
| `service/employee/EmployeeService.java` | Accept `EmployeePrincipalDto`; inject `EmployeeResourceAssembler`; add `findAllAsTable`, `getById` |
| `controller/api/EmployeeControllerApi.java` | Use `EmployeePrincipalDto`; remove assembler; `@RequestParam Long id` |
| `service/inputoutput/InputService.java` | `Employee` → `EmployeePrincipalDto`; `createdBy.eq(e)` → `createdBy.id.eq(id)` |
| `controller/api/inputoutput/InputApiController.java` | Use `EmployeePrincipalDto`; remove assembler injection |
| `service/inputoutput/OutputService.java` | Same as InputService |
| `controller/api/inputoutput/OutputApiController.java` | Same as InputApiController |
| `service/inputoutput/CryptoInputService.java` | Same as InputService |
| `controller/api/inputoutput/CryptoInputApiController.java` | Same as InputApiController |
| `service/inputoutput/CryptoOutputService.java` | Same as OutputService |
| `controller/api/inputoutput/CryptoOutputApiController.java` | Same as OutputApiController |
| `service/ConversionsService.java` | `Employee` → `EmployeePrincipalDto`; inject `ConversionResourceAssembler`; add `findAllAsTable` |
| `controller/api/ConversionControllerApi.java` | Use `EmployeePrincipalDto`; remove assembler |
| `service/requisites/BankRequisitesService.java` | `Employee` → `EmployeePrincipalDto`; inject `BankRequisitesAssembler`; add `findAllAsTable` |
| `service/requisites/CryptoRequisitesService.java` | Same as BankRequisitesService |
| `controller/api/RequisitesApiController.java` | Use `EmployeePrincipalDto`; remove assemblers |
| `controller/api/CommonReferenceControllerApi.java` | Inject assembler into service; remove from controller |
| `service/reference/CommonReferenceService.java` | Inject `CommonReferenceResourceAssembler`; add `findAllAsTable` |
| `controller/web/**` (16 files) | `@AuthenticationPrincipal Employee` → `EmployeePrincipalDto`; resolve entity for write ops |

### Test files
| File | Change |
|------|--------|
| `test/.../service/security/AppUserDetailsServiceTest.java` | Assert returns `EmployeePrincipalDto`; verify `hasRole` works |
| `test/.../dto/EmployeePrincipalDtoTest.java` | New: test `hasRole`, `isEnabled`, serialization |

---

## Task 1: Add MapStruct to pom.xml

**Files:**
- Modify: `pom.xml`

- [ ] **Step 1: Add MapStruct dependency**

In `<dependencies>`, after the Lombok entry, add:
```xml
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct</artifactId>
    <version>1.5.5.Final</version>
</dependency>
```

- [ ] **Step 2: Update maven-compiler-plugin annotationProcessorPaths**

Find the `maven-compiler-plugin` in `<build><plugins>`. Add `<annotationProcessorPaths>` with Lombok before MapStruct:
```xml
<configuration>
    <source>17</source>
    <target>17</target>
    <annotationProcessorPaths>
        <path>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <version>1.18.28</version>
        </path>
        <path>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok-mapstruct-binding</artifactId>
            <version>0.2.0</version>
        </path>
        <path>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct-processor</artifactId>
            <version>1.5.5.Final</version>
        </path>
    </annotationProcessorPaths>
</configuration>
```

> **Why Lombok first:** MapStruct reads getters/setters generated by Lombok. If Lombok runs after MapStruct, the mapper generates empty implementations.

- [ ] **Step 3: Verify compilation**

```bash
cd /Users/aleksandrefimov/Code/github.com/zafiran/zafiran_client
mvn compile -q
```
Expected: `BUILD SUCCESS`

- [ ] **Step 4: Commit**

```bash
git add pom.xml
git commit -m "build: add MapStruct 1.5.5.Final with Lombok binding"
```

---

## Task 2: Create EmployeePrincipalDto

**Files:**
- Create: `src/main/java/kg/addtech/brokersclient/dto/security/EmployeePrincipalDto.java`
- Create: `src/test/java/kg/addtech/brokersclient/dto/EmployeePrincipalDtoTest.java`

- [ ] **Step 1: Write failing test**

Create `src/test/java/kg/addtech/brokersclient/dto/EmployeePrincipalDtoTest.java`:

```java
package kg.addtech.brokersclient.dto;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class EmployeePrincipalDtoTest {

    private EmployeePrincipalDto buildPrincipal(boolean enabled, String... roles) {
        return EmployeePrincipalDto.builder()
                .id(1L)
                .email("test@test.com")
                .fullName("Test User")
                .phone("0700000000")
                .password("encoded")
                .enabled(enabled)
                .authorities(List.of(roles).stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList())
                .sidebars(List.of())
                .build();
    }

    @Test
    void isEnabled_reflectsEnabledField() {
        assertThat(buildPrincipal(true, "ROLE_CLIENT").isEnabled()).isTrue();
        assertThat(buildPrincipal(false, "ROLE_CLIENT").isEnabled()).isFalse();
    }

    @Test
    void hasRole_returnsTrueWhenRolePresent() {
        EmployeePrincipalDto principal = buildPrincipal(true, "ROLE_ADMIN");
        assertThat(principal.hasRole("ROLE_ADMIN")).isTrue();
        assertThat(principal.hasRole("ROLE_CLIENT")).isFalse();
    }

    @Test
    void getUsername_returnsEmail() {
        assertThat(buildPrincipal(true, "ROLE_CLIENT").getUsername()).isEqualTo("test@test.com");
    }

    @Test
    void isSerializable() {
        EmployeePrincipalDto dto = buildPrincipal(true, "ROLE_CLIENT");
        assertThatCode(() -> {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            new ObjectOutputStream(baos).writeObject(dto);
        }).doesNotThrowAnyException();
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
mvn test -pl . -Dtest=EmployeePrincipalDtoTest -q 2>&1 | tail -5
```
Expected: FAIL — `EmployeePrincipalDto` not found

- [ ] **Step 3: Create EmployeePrincipalDto**

Create `src/main/java/kg/addtech/brokersclient/dto/security/EmployeePrincipalDto.java`:

```java
package kg.addtech.brokersclient.dto.security;

import kg.addtech.brokersclient.entity.security.SecuritySidebar;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.Collection;

@Getter
@Builder
public class EmployeePrincipalDto implements UserDetails, Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private String password;
    private boolean enabled;
    private Collection<? extends GrantedAuthority> authorities;
    private Collection<SecuritySidebar> sidebars; // SecuritySidebar extends BaseEntity which is Serializable

    @Override public boolean isEnabled()               { return enabled; }
    @Override public boolean isAccountNonExpired()     { return true; }
    @Override public boolean isAccountNonLocked()      { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public String  getUsername()             { return email; }

    /**
     * Checks if principal has the given authority string.
     * Mirrors Employee.hasRole() for use in service layer filtering.
     */
    public boolean hasRole(String role) {
        return authorities.stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

```bash
mvn test -pl . -Dtest=EmployeePrincipalDtoTest -q 2>&1 | tail -5
```
Expected: `BUILD SUCCESS`

- [ ] **Step 5: Commit**

```bash
git add src/main/java/kg/addtech/brokersclient/dto/security/EmployeePrincipalDto.java \
        src/test/java/kg/addtech/brokersclient/dto/EmployeePrincipalDtoTest.java
git commit -m "feat: add EmployeePrincipalDto — UserDetails without JPA entity"
```

---

## Task 3: Update AppUserDetailsService

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/service/security/AppUserDetailsService.java`
- Modify: `src/test/java/kg/addtech/brokersclient/service/security/AppUserDetailsServiceTest.java`

- [ ] **Step 1: Read existing test to understand pattern**

Read `src/test/java/kg/addtech/brokersclient/service/security/AppUserDetailsServiceTest.java` to understand the test structure before modifying it.

- [ ] **Step 2: Add assertions to test that return type is EmployeePrincipalDto and role merging works**

Add these tests to the existing test class (keep existing tests intact):

```java
@Test
void loadUserByUsername_returnsEmployeePrincipalDto() {
    UserDetails result = appUserDetailsService.loadUserByUsername("existing-user@test.com");
    assertThat(result).isInstanceOf(EmployeePrincipalDto.class);
    EmployeePrincipalDto dto = (EmployeePrincipalDto) result;
    assertThat(dto.getId()).isNotNull();
    assertThat(dto.getEmail()).isEqualTo("existing-user@test.com");
    assertThat(dto.getAuthorities()).isNotEmpty();
}

@Test
void loadUserByUsername_mergesSingleRoleAndRolesSet() {
    // Arrange: create employee with a single role (via getRole()) AND a separate role (via getRoles())
    // The service must merge both into authorities — employee.getRole() + employee.getRoles()
    UserDetails result = appUserDetailsService.loadUserByUsername("existing-user@test.com");
    EmployeePrincipalDto dto = (EmployeePrincipalDto) result;

    // The combined authority set must contain authorities from BOTH getRole() and getRoles().
    // For any test user, at minimum ROLE_CLIENT should appear.
    assertThat(dto.getAuthorities())
        .extracting(GrantedAuthority::getAuthority)
        .contains("ROLE_CLIENT");  // adjust to match Flyway-seeded role code for this test user
}
```

> **Note:** Adjust `"existing-user@test.com"` and `"ROLE_CLIENT"` to match the actual test user credentials and role codes seeded by Flyway migrations in the test database. Read the existing `AppUserDetailsServiceTest` to find the correct fixture values.

- [ ] **Step 3: Run test to verify it fails**

```bash
mvn test -pl . -Dtest=AppUserDetailsServiceTest -q 2>&1 | tail -10
```
Expected: FAIL — result is `Employee`, not `EmployeePrincipalDto`

- [ ] **Step 4: Update AppUserDetailsService**

Replace the method body in `AppUserDetailsService.loadUserByUsername`. The validation and role-building logic is unchanged; only the return type changes:

```java
package kg.addtech.brokersclient.service.security;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.entity.security.SecuritySidebar;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class AppUserDetailsService implements UserDetailsService {

    private final EmployeeService employeeService;
    private CommonReference status;
    private final CommonReferenceService commonReferenceService;

    @Autowired
    public AppUserDetailsService(
            EmployeeService employeeService,
            CommonReferenceService commonReferenceService) {
        this.employeeService = employeeService;
        this.commonReferenceService = commonReferenceService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException, DisabledException {
        Employee employee = employeeService.findByEmailOrPhone(username);

        if (employee == null)
            throw new UsernameNotFoundException(String.format("Employee with login %s not found", username));

        if (!employee.getStatus().equals(status))
            throw new DisabledException(String.format("Пользователь не активен %s", username));

        // Defensive copy to avoid Hibernate dirty-flush of the @ManyToMany persistent collection
        Set<SecurityRole> roles = new HashSet<>(employee.getRoles());
        roles.add(employee.getRole());

        Collection<SimpleGrantedAuthority> authorities = roles.stream()
                .map(SecurityRole::getCode)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        List<SecuritySidebar> sidebars = roles.stream()
                .flatMap(role -> role.getSidebars().stream())
                .distinct()
                .sorted(Comparator.comparingInt(SecuritySidebar::getPosition))
                .collect(Collectors.toList());

        return EmployeePrincipalDto.builder()
                .id(employee.getId())
                .email(employee.getEmail())
                .fullName(employee.getFullName())
                .phone(employee.getPhone())
                .password(employee.getPassword())
                .enabled(employee.isEnabled())
                .authorities(authorities)
                .sidebars(sidebars)
                .build();
    }

    @PostConstruct
    public void init() {
        status = commonReferenceService.findByTypeIdAndCode(1L, "2");
    }
}
```

- [ ] **Step 5: Run test to verify it passes**

```bash
mvn test -pl . -Dtest=AppUserDetailsServiceTest -q 2>&1 | tail -5
```
Expected: `BUILD SUCCESS`

- [ ] **Step 6: Commit**

```bash
git add src/main/java/kg/addtech/brokersclient/service/security/AppUserDetailsService.java \
        src/test/java/kg/addtech/brokersclient/service/security/AppUserDetailsServiceTest.java
git commit -m "feat: AppUserDetailsService returns EmployeePrincipalDto instead of Employee entity"
```

---

## Task 4: Fix AuditorAware for EmployeePrincipalDto

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/configuration/ApplicationConfiguration.java`

> **Why this is critical:** `AuditorAware<Employee>` currently does `instanceof Employee` check. After SecurityContext holds `EmployeePrincipalDto`, this check fails → `@CreatedBy`/`@UpdatedBy` returns empty → all audited write operations lose the audit trail at runtime (no compile-time error).

- [ ] **Step 1: Update ApplicationConfiguration.auditorProvider()**

Inject `EmployeeRepository` into the bean and load the `Employee` entity by ID when the principal is `EmployeePrincipalDto`:

```java
package kg.addtech.brokersclient.configuration;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.repository.EmployeeRepository;
import kg.addtech.brokersclient.storage.StorageService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Objects;
import java.util.Optional;

@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class ApplicationConfiguration {

    private final EmployeeRepository employeeRepository;

    public ApplicationConfiguration(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(8);
    }

    @Bean
    public AuditorAware<Employee> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (Objects.isNull(authentication) || !authentication.isAuthenticated()) {
                return Optional.empty();
            }
            if (authentication.getPrincipal() instanceof EmployeePrincipalDto principal) {
                return employeeRepository.findById(principal.getId());
            }
            return Optional.empty();
        };
    }

    @Bean
    ApplicationRunner init(StorageService storageService) {
        return (args) -> storageService.init();
    }
}
```

- [ ] **Step 2: Verify compilation**

```bash
mvn compile -q 2>&1 | tail -5
```
Expected: `BUILD SUCCESS`

- [ ] **Step 3: Commit**

```bash
git add src/main/java/kg/addtech/brokersclient/configuration/ApplicationConfiguration.java
git commit -m "fix: update AuditorAware to resolve Employee from EmployeePrincipalDto principal"
```

---

## Task 5: Create AttachmentDto + AttachmentMapper

**Files:**
- Create: `src/main/java/kg/addtech/brokersclient/dto/AttachmentDto.java`
- Create: `src/main/java/kg/addtech/brokersclient/mapper/AttachmentMapper.java`

- [ ] **Step 1: Create AttachmentDto**

```java
package kg.addtech.brokersclient.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AttachmentDto {
    private Long id;
    private String uid;
    private String originalFilename;
}
```

- [ ] **Step 2: Create AttachmentMapper**

```java
package kg.addtech.brokersclient.mapper;

import kg.addtech.brokersclient.dto.AttachmentDto;
import kg.addtech.brokersclient.entity.Attachment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AttachmentMapper {
    AttachmentDto toDto(Attachment attachment);
}
```

- [ ] **Step 3: Verify compilation**

```bash
mvn compile -q 2>&1 | tail -5
```
Expected: `BUILD SUCCESS` (MapStruct generates `AttachmentMapperImpl` in `target/generated-sources`)

- [ ] **Step 4: Commit**

```bash
git add src/main/java/kg/addtech/brokersclient/dto/AttachmentDto.java \
        src/main/java/kg/addtech/brokersclient/mapper/AttachmentMapper.java
git commit -m "feat: add AttachmentDto and MapStruct AttachmentMapper"
```

---

## Task 6: Update AttachmentService + AttachmentControllerApi

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/service/AttachmentService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/controller/api/AttachmentControllerApi.java`

- [ ] **Step 1: Update AttachmentService**

`AttachmentService` uses an **explicit constructor** (not `@RequiredArgsConstructor`). Add `AttachmentMapper` as a new constructor parameter. Full updated constructor and new methods:

```java
package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.configuration.property.StorageProperties;
import kg.addtech.brokersclient.dto.AttachmentDto;
import kg.addtech.brokersclient.entity.Attachment;
import kg.addtech.brokersclient.exception.NotImplementedException;
import kg.addtech.brokersclient.form.AttachmentForm;
import kg.addtech.brokersclient.mapper.AttachmentMapper;
import kg.addtech.brokersclient.repository.AttachmentRepository;
import kg.addtech.brokersclient.service.crud.AbstractCrudService;
import kg.addtech.brokersclient.storage.StorageService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;

@Service
public class AttachmentService extends AbstractCrudService<AttachmentForm, Attachment> {

    private final StorageService storageService;
    private final StorageProperties storageProperties;
    private final AttachmentRepository attachmentRepository;
    private final AttachmentMapper attachmentMapper;  // NEW

    public AttachmentService(
            JpaRepository<Attachment, Long> repository,
            QuerydslPredicateExecutor<Attachment> predicateExecutor,
            StorageService storageService,
            StorageProperties storageProperties,
            AttachmentRepository attachmentRepository,
            AttachmentMapper attachmentMapper) {          // NEW parameter
        super(repository, predicateExecutor);
        this.storageService = storageService;
        this.storageProperties = storageProperties;
        this.attachmentRepository = attachmentRepository;
        this.attachmentMapper = attachmentMapper;          // NEW assignment
    }

    @Override
    public Attachment create(AttachmentForm form) {
        // unchanged
    }

    @Override
    public Attachment update(AttachmentForm attachmentForm, Attachment attachment) {
        throw new NotImplementedException();
    }

    public AttachmentDto findByUid(String uid) {
        return attachmentMapper.toDto(attachmentRepository.findByUid(uid));
    }

    public AttachmentDto findById(Long id) {
        return attachmentMapper.toDto(
                attachmentRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Attachment not found: " + id)));
    }
}
```

- [ ] **Step 2: Update AttachmentControllerApi**

Replace entity references with DTO. `@PathVariable Attachment attachment` → `@PathVariable Long attachmentId`.

> **URL path note:** Spring matches path variables by **position**, not by name. Renaming `{attachment}` to `{attachmentId}` does NOT change the URL structure — both have two segments after `/img/`. Clients are unaffected. Verify by searching frontend Freemarker templates:
> ```bash
> grep -r "api/attachment/img" src/main/resources/templates/
> ```
> Expected: any matches use `/api/attachment/img/<id>/<uid>` which remains structurally identical.

`attachmentService.findByUid(uid)` now returns `AttachmentDto`:

```java
package kg.addtech.brokersclient.controller.api;

import javassist.NotFoundException;
import kg.addtech.brokersclient.dto.AttachmentDto;
import kg.addtech.brokersclient.service.AttachmentService;
import kg.addtech.brokersclient.storage.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/attachment")
public class AttachmentControllerApi {
    private final static Logger LOGGER = LoggerFactory.getLogger(AttachmentControllerApi.class);

    private final StorageService storageService;
    private final AttachmentService attachmentService;

    public AttachmentControllerApi(StorageService storageService, AttachmentService attachmentService) {
        this.storageService = storageService;
        this.attachmentService = attachmentService;
    }

    @GetMapping("/img/{attachmentId}/{uid}")
    public ResponseEntity<InputStreamResource> getImage(
            @PathVariable Long attachmentId,
            @PathVariable String uid
    ) {
        AttachmentDto attachment = attachmentService.findById(attachmentId);
        if (!attachment.getUid().equals(uid)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        InputStreamResource inputStreamResource = null;
        try {
            inputStreamResource = new InputStreamResource(
                    this.storageService.loadAsResource(attachment.getUid()).getInputStream()
            );
        } catch (IOException e) {
            LOGGER.error(e.getMessage(), e);
        }

        return new ResponseEntity<>(inputStreamResource, HttpStatus.OK);
    }

    @GetMapping("/{uid}")
    public HttpEntity<byte[]> getFile(@PathVariable String uid, HttpServletResponse response) throws IOException, NotFoundException {
        AttachmentDto attachment = attachmentService.findByUid(uid);
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        String fileFormat = "";
        try {
            fileFormat = attachment.getOriginalFilename()
                    .substring(attachment.getOriginalFilename().lastIndexOf('.'));
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
        String fileName = LocalDateTime.now().toString();
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName + fileFormat);
        InputStreamResource inputStreamResource =
                new InputStreamResource(this.storageService.loadAsResource(uid).getInputStream());
        return new HttpEntity<>(inputStreamResource.getInputStream().readAllBytes());
    }
}
```

> **Note:** The URL pattern for `getImage` changes from `/img/{attachment}/{uid}` to `/img/{attachmentId}/{uid}`. Verify whether the frontend uses this endpoint and update URL patterns if needed.

- [ ] **Step 3: Verify compilation**

```bash
mvn compile -q 2>&1 | tail -5
```
Expected: `BUILD SUCCESS`

- [ ] **Step 4: Commit**

```bash
git add src/main/java/kg/addtech/brokersclient/service/AttachmentService.java \
        src/main/java/kg/addtech/brokersclient/controller/api/AttachmentControllerApi.java
git commit -m "feat: AttachmentService returns AttachmentDto; AttachmentControllerApi uses Long id"
```

---

## Task 7: Update EmployeeService + EmployeeControllerApi

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/service/employee/EmployeeService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/controller/api/EmployeeControllerApi.java`

- [ ] **Step 1: Update EmployeeService**

`EmployeeService` uses an **explicit constructor** (not `@RequiredArgsConstructor`). Add `EmployeeResourceAssembler` as a new constructor parameter. Full constructor shown below.

> **Note on `findAll` param:** The current `findAll(Predicate, Pageable, Employee)` body never uses the `employee` param. Change to `EmployeePrincipalDto` to keep all service signatures consistent, but note the body does not need to use it.

> **`@Transactional` is load-bearing in `getById`:** `EmployeeViewResource` constructor accesses `employee.getAnketa()` which is a lazy `@ManyToOne`. Removing `@Transactional(readOnly = true)` from `getById` will cause `LazyInitializationException` at runtime. Do not remove it.

```java
// Additional imports needed:
import kg.addtech.brokersclient.assembler.datatable.EmployeeResourceAssembler;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.resource.EmployeeViewResource;
import kg.addtech.brokersclient.resource.datatable.EmployeeResource;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.table.core.TableRequestData;
import org.springframework.transaction.annotation.Transactional;

// Updated field list (add to existing):
private final EmployeeResourceAssembler employeeResourceAssembler;  // NEW

// Full updated constructor (add employeeResourceAssembler as last param):
public EmployeeService(
        PasswordEncoder passwordEncoder,
        EmployeeRepository employeeRepository,
        CommonReferenceService commonReferenceService,
        SecurityRoleService securityRoleService,
        AttachmentService attachmentService,
        EmployeeResourceAssembler employeeResourceAssembler) {  // NEW
    super(employeeRepository, employeeRepository);
    this.passwordEncoder = passwordEncoder;
    this.employeeRepository = employeeRepository;
    this.commonReferenceService = commonReferenceService;
    this.securityRoleService = securityRoleService;
    this.attachmentService = attachmentService;
    this.employeeResourceAssembler = employeeResourceAssembler;  // NEW
}

// Change existing findAll signature (body unchanged):
@NotNull
public Page<Employee> findAll(Predicate predicate, @NotNull Pageable pageable,
                              @NotNull EmployeePrincipalDto principal) {
    BooleanBuilder builder = new BooleanBuilder(predicate);
    QEmployee root = QEmployee.employee;
    builder.and(root.role.code.eq("ROLE_ADMIN").not());
    return findAll(builder.getValue(), pageable);
}

// Add new methods:

// Used by web controllers (Category B) to resolve entity from principal ID
public Employee findById(Long id) {
    return employeeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Employee not found: " + id));
}

@Transactional(readOnly = true)
public TableResource<EmployeeResource> findAllAsTable(Predicate predicate,
                                                       TableRequestData requestData,
                                                       EmployeePrincipalDto principal) {
    Page<Employee> page = findAll(predicate, requestData.getPageable(), principal);
    return employeeResourceAssembler.toTableResource(page, requestData);
}

@Transactional(readOnly = true)
// @Transactional is load-bearing: EmployeeViewResource constructor accesses both
// employee.getAnketa() (lazy @ManyToOne) and employee.getStatus().getSelectorTitle() (lazy @ManyToOne).
// Removing this annotation will cause LazyInitializationException at runtime.
public EmployeeViewResource getById(Long id) {
    Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Employee not found: " + id));
    return new EmployeeViewResource(employee);
}
```

- [ ] **Step 2: Update EmployeeControllerApi**

Remove assembler injection. Use `EmployeePrincipalDto`. Use `Long id` for `@RequestParam`:

```java
package kg.addtech.brokersclient.controller.api;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.resource.EmployeeViewResource;
import kg.addtech.brokersclient.resource.datatable.EmployeeResource;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employee")
public class EmployeeControllerApi {

    private final EmployeeService employeeService;

    public EmployeeControllerApi(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping("/table")
    public TableResource<EmployeeResource> employees(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Employee.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return employeeService.findAllAsTable(predicate, requestData, principal);
    }

    @GetMapping
    public EmployeeViewResource employees(@RequestParam("id") Long id) {
        return employeeService.getById(id);
    }
}
```

- [ ] **Step 3: Verify compilation**

```bash
mvn compile -q 2>&1 | tail -5
```
Expected: `BUILD SUCCESS`

- [ ] **Step 4: Commit**

```bash
git add src/main/java/kg/addtech/brokersclient/service/employee/EmployeeService.java \
        src/main/java/kg/addtech/brokersclient/controller/api/EmployeeControllerApi.java
git commit -m "feat: EmployeeService injects assembler, returns DTOs; EmployeeControllerApi uses EmployeePrincipalDto"
```

---

## Task 8: Update InputService + InputApiController

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/service/inputoutput/InputService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/controller/api/inputoutput/InputApiController.java`

- [ ] **Step 1: Update InputService — change all Employee params to EmployeePrincipalDto**

Key change: `employee.hasRole("ROLE_ADMIN")` → `principal.hasRole("ROLE_ADMIN")`
Key change: `qInput.createdBy.eq(employee)` → `qInput.createdBy.id.eq(principal.getId())`
Inject `InputResourceAssembler`. Add `@Transactional(readOnly = true)` to query methods.

For every method of the form:
```java
public Page<Input> findXxx(Predicate predicate, Pageable pageable, Employee employee) {
    ...
    if (!employee.hasRole("ROLE_ADMIN")) {
        builder.and(qInput.createdBy.eq(employee));
    }
    ...
}
```

Change to:
```java
@Transactional(readOnly = true)
public TableResource<InputResource> findXxxAsTable(Predicate predicate, TableRequestData requestData,
                                                    EmployeePrincipalDto principal) {
    BooleanBuilder builder = new BooleanBuilder(predicate);
    QInput qInput = QInput.input;
    builder.and(qInput.status.code.eq("XXX"));
    builder.and(qInput.type.eq(ActionType.INPUT));
    if (!principal.hasRole("ROLE_ADMIN")) {
        builder.and(qInput.createdBy.id.eq(principal.getId()));  // id.eq() not eq(entity)
    }
    Page<Input> page = repository.findAll(builder.getValue(), requestData.getPageable());
    return inputResourceAssembler.toTableResource(page, requestData);
}
```

Do the same for all count methods: `findAllCount(Predicate, Employee)` → `findAllCount(Predicate, EmployeePrincipalDto)`.

Add `InputResourceAssembler` field and constructor parameter.

Add imports:
```java
import kg.addtech.brokersclient.assembler.datatable.inputoutput.InputResourceAssembler;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.resource.datatable.inputoutput.InputResource;
import kg.addtech.brokersclient.table.core.TableRequestData;
import org.springframework.transaction.annotation.Transactional;
```

The full list of methods to update (12 methods total):
- `findAll` → `findAllAsTable` (returns `TableResource<InputResource>`)
- `findCanceled` → `findCanceledAsTable`
- `findConfirmed` → `findConfirmedAsTable`
- `findCanceledByClient` → `findCanceledByClientAsTable`
- `findConfirmedByClient` → `findConfirmedByClientAsTable`
- `findExecuted` → `findExecutedAsTable`
- `findAllCount(Predicate, Employee)` → param `EmployeePrincipalDto`
- `findAllCount(Employee)` → param `EmployeePrincipalDto`
- `canceledCount` → param `EmployeePrincipalDto`
- `confirmedCount` → param `EmployeePrincipalDto`
- `executedCount` → param `EmployeePrincipalDto`
- `canceledCountByClient` → param `EmployeePrincipalDto`
- `confirmedCountByClient` → param `EmployeePrincipalDto`

- [ ] **Step 2: Update InputApiController**

Remove `InputResourceAssembler` injection. Use `EmployeePrincipalDto`. Call renamed service methods:

```java
package kg.addtech.brokersclient.controller.api.inputoutput;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.resource.datatable.inputoutput.InputResource;
import kg.addtech.brokersclient.service.inputoutput.InputService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/input")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class InputApiController {

    InputService service;   // assembler removed

    @PostMapping("/table")
    public TableResource<InputResource> all(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findAllAsTable(predicate, requestData, principal);
    }

    // ... same pattern for all other table endpoints

    @GetMapping("/count")
    public Long countAll(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate
    ) {
        return service.findAllCount(predicate, principal);
    }

    // ... same pattern for all other count endpoints
}
```

- [ ] **Step 3: Verify compilation**

```bash
mvn compile -q 2>&1 | tail -5
```
Expected: `BUILD SUCCESS`

- [ ] **Step 4: Commit**

```bash
git add src/main/java/kg/addtech/brokersclient/service/inputoutput/InputService.java \
        src/main/java/kg/addtech/brokersclient/controller/api/inputoutput/InputApiController.java
git commit -m "feat: InputService accepts EmployeePrincipalDto, returns DTOs; InputApiController cleaned"
```

---

## Task 9: Update OutputService + OutputApiController

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/service/inputoutput/OutputService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/controller/api/inputoutput/OutputApiController.java`

- [ ] **Step 1: Apply same pattern as Task 8 to OutputService**

Same changes:
- Inject `OutputResourceAssembler`
- All `Employee` params → `EmployeePrincipalDto principal`
- `createdBy.eq(employee)` → `createdBy.id.eq(principal.getId())`
- Return `TableResource<OutputResource>` from table methods
- Add `@Transactional(readOnly = true)` to query methods

- [ ] **Step 2: Update OutputApiController**

Remove `OutputResourceAssembler` injection. Use `EmployeePrincipalDto`. Call service methods directly.

- [ ] **Step 3: Verify compilation**

```bash
mvn compile -q 2>&1 | tail -5
```
Expected: `BUILD SUCCESS`

- [ ] **Step 4: Commit**

```bash
git add src/main/java/kg/addtech/brokersclient/service/inputoutput/OutputService.java \
        src/main/java/kg/addtech/brokersclient/controller/api/inputoutput/OutputApiController.java
git commit -m "feat: OutputService accepts EmployeePrincipalDto, returns DTOs; OutputApiController cleaned"
```

---

## Task 10: Update CryptoInputService + CryptoInputApiController

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/service/inputoutput/CryptoInputService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/controller/api/inputoutput/CryptoInputApiController.java`

- [ ] **Step 1: Apply same pattern as Task 8**

`CryptoInputService` uses `InputResourceAssembler` (same assembler as `InputService`). Inject it here as well.

- [ ] **Step 2: Update CryptoInputApiController** (same as InputApiController)

- [ ] **Step 3: Verify compilation + commit**

```bash
mvn compile -q && \
git add src/main/java/kg/addtech/brokersclient/service/inputoutput/CryptoInputService.java \
        src/main/java/kg/addtech/brokersclient/controller/api/inputoutput/CryptoInputApiController.java && \
git commit -m "feat: CryptoInputService + CryptoInputApiController entity isolation"
```

---

## Task 11: Update CryptoOutputService + CryptoOutputApiController

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/service/inputoutput/CryptoOutputService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/controller/api/inputoutput/CryptoOutputApiController.java`

- [ ] **Step 1: Apply same pattern as Task 9**

`CryptoOutputService` uses `OutputResourceAssembler`.

- [ ] **Step 2: Update CryptoOutputApiController** (same as OutputApiController)

- [ ] **Step 3: Verify compilation + commit**

```bash
mvn compile -q && \
git add src/main/java/kg/addtech/brokersclient/service/inputoutput/CryptoOutputService.java \
        src/main/java/kg/addtech/brokersclient/controller/api/inputoutput/CryptoOutputApiController.java && \
git commit -m "feat: CryptoOutputService + CryptoOutputApiController entity isolation"
```

---

## Task 12: Update ConversionsService + ConversionControllerApi

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/service/ConversionsService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/controller/api/ConversionControllerApi.java`

- [ ] **Step 1: Update ConversionsService**

Inject `ConversionResourceAssembler`. Add `findAllAsTable`. Change `Employee` → `EmployeePrincipalDto` in `findAll` and both `count` methods:

```java
// Change findAll signature and body:
@Transactional(readOnly = true)
public TableResource<ConversionResource> findAllAsTable(
        Predicate predicate, TableRequestData requestData,
        EmployeePrincipalDto principal, String status) {
    Page<Conversion> page = findAll(predicate, requestData.getPageable(), principal, status);
    return conversionResourceAssembler.toTableResource(page, requestData);
}

public Page<Conversion> findAll(Predicate predicate, Pageable pageable,
                                 EmployeePrincipalDto principal, String status) {
    BooleanBuilder builder = new BooleanBuilder(predicate);
    QConversion root = QConversion.conversion;
    builder.and(root.status.code.eq(status.toUpperCase(Locale.ROOT)));
    if (!principal.hasRole("ROLE_ADMIN")) {
        builder.and(root.createdBy.id.eq(principal.getId()));
    }
    return conversionRepository.findAll(builder.getValue(), pageable);
}

public Long count(Predicate predicate, EmployeePrincipalDto principal, String status) { ... }
public Long count(Predicate predicate, EmployeePrincipalDto principal) { ... }
```

- [ ] **Step 2: Update ConversionControllerApi**

```java
@PostMapping("/{status}")
public TableResource<ConversionResource> table(
        @AuthenticationPrincipal EmployeePrincipalDto principal,
        @QuerydslPredicate(root = Conversion.class) Predicate predicate,
        @RequestBody TableRequestData requestData,
        @PathVariable String status
) {
    return conversionsService.findAllAsTable(predicate, requestData, principal, status);
}

@GetMapping("/{status}/count")
public Long count(
        @AuthenticationPrincipal EmployeePrincipalDto principal,
        @QuerydslPredicate(root = Conversion.class) Predicate predicate,
        @PathVariable String status
) {
    return conversionsService.count(predicate, principal, status);
}
```

- [ ] **Step 3: Verify compilation + commit**

```bash
mvn compile -q && \
git add src/main/java/kg/addtech/brokersclient/service/ConversionsService.java \
        src/main/java/kg/addtech/brokersclient/controller/api/ConversionControllerApi.java && \
git commit -m "feat: ConversionsService + ConversionControllerApi entity isolation"
```

---

## Task 13: Update BankRequisitesService + CryptoRequisitesService + RequisitesApiController

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/service/requisites/BankRequisitesService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/service/requisites/CryptoRequisitesService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/controller/api/RequisitesApiController.java`

- [ ] **Step 1: Update BankRequisitesService**

`findAll` already uses `root.createdBy.id.eq(employee.getId())` — just swap `Employee employee` → `EmployeePrincipalDto principal` and use `principal.getId()`.

Inject `BankRequisitesAssembler`. Add `findAllAsTable`:

```java
@Transactional(readOnly = true)
public TableResource<BankRequisitesResource> findAllAsTable(
        Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
    Page<BankRequisites> page = findAll(predicate, requestData.getPageable(), principal);
    return bankRequisitesAssembler.toTableResource(page, requestData);
}

public Page<BankRequisites> findAll(Predicate predicate, Pageable pageable,
                                     EmployeePrincipalDto principal) {
    BooleanBuilder builder = new BooleanBuilder(predicate);
    QBankRequisites root = QBankRequisites.bankRequisites;
    builder.and(root.createdBy.id.eq(principal.getId()));
    return repository.findAll(builder.getValue(), pageable);
}
```

- [ ] **Step 2: Update CryptoRequisitesService** (same pattern as BankRequisitesService)

Inject `CryptoRequisitesAssembler`. Add `findAllAsTable`. Change `Employee` param to `EmployeePrincipalDto`.

- [ ] **Step 3: Update RequisitesApiController**

Remove assembler injections. Use `EmployeePrincipalDto`. Call `findAllAsTable` on services:

```java
@PostMapping("/bank/table")
public TableResource<BankRequisitesResource> bank(
        @AuthenticationPrincipal EmployeePrincipalDto principal,
        @QuerydslPredicate(root = BankRequisites.class) Predicate predicate,
        @RequestBody TableRequestData requestData
) {
    return bankRequisitesService.findAllAsTable(predicate, requestData, principal);
}

@PostMapping("/crypto/table")
public TableResource<CryptoRequisitesResource> crypto(
        @AuthenticationPrincipal EmployeePrincipalDto principal,
        @QuerydslPredicate(root = CryptoRequisites.class) Predicate predicate,
        @RequestBody TableRequestData requestData
) {
    return cryptoRequisitesService.findAllAsTable(predicate, requestData, principal);
}
```

- [ ] **Step 4: Verify compilation + commit**

```bash
mvn compile -q && \
git add src/main/java/kg/addtech/brokersclient/service/requisites/BankRequisitesService.java \
        src/main/java/kg/addtech/brokersclient/service/requisites/CryptoRequisitesService.java \
        src/main/java/kg/addtech/brokersclient/controller/api/RequisitesApiController.java && \
git commit -m "feat: Requisites services + controller entity isolation"
```

---

## Task 14: Update CommonReferenceService + CommonReferenceControllerApi

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/service/reference/CommonReferenceService.java`
- Modify: `src/main/java/kg/addtech/brokersclient/controller/api/CommonReferenceControllerApi.java`

- [ ] **Step 1: Check CommonReferenceControllerApi for Entity usage**

Read `CommonReferenceControllerApi.java`. It currently uses `@QuerydslPredicate(root = CommonReference.class)` but **no** `@AuthenticationPrincipal Employee`. The only change needed is to move the assembler call into the service.

- [ ] **Step 2: Update CommonReferenceService**

Inject `CommonReferenceResourceAssembler`. Add `findAllAsTable`:

```java
@Transactional(readOnly = true)
public TableResource<ReferenceResource> findAllAsTable(Predicate predicate, TableRequestData requestData) {
    Page<CommonReference> page = findAll(predicate, requestData.getPageable());
    return commonReferenceResourceAssembler.toTableResource(page, requestData);
}
```

- [ ] **Step 3: Update CommonReferenceControllerApi**

Remove assembler injection. Call `findAllAsTable` on service:

```java
@PostMapping("/table")
public TableResource<ReferenceResource> commonReference(
        @QuerydslPredicate(root = CommonReference.class) Predicate predicate,
        @RequestBody TableRequestData requestData
) {
    return commonReferenceService.findAllAsTable(predicate, requestData);
}
```

- [ ] **Step 4: Verify compilation + commit**

```bash
mvn compile -q && \
git add src/main/java/kg/addtech/brokersclient/service/reference/CommonReferenceService.java \
        src/main/java/kg/addtech/brokersclient/controller/api/CommonReferenceControllerApi.java && \
git commit -m "feat: CommonReferenceService returns DTOs; CommonReferenceControllerApi cleaned"
```

---

## Task 15: Update Web Controllers — @AuthenticationPrincipal Swap

**Files:**
- Modify 16 web controller files in `controller/web/`

> **Context:** Web controllers are out of scope for full entity isolation. However, because `SecurityContext` now holds `EmployeePrincipalDto` instead of `Employee`, `@AuthenticationPrincipal Employee` will resolve to `null` at runtime. Two types of changes are needed:
> 1. **Read-only methods** — simple type swap: `Employee employee` → `EmployeePrincipalDto principal`
> 2. **Write methods that pass employee to services** — resolve entity after getting DTO: `Employee employee = employeeService.findById(principal.getId()).orElseThrow()`

- [ ] **Step 1: Identify all occurrences**

```bash
grep -rn "@AuthenticationPrincipal Employee" \
  src/main/java/kg/addtech/brokersclient/controller/web/ \
  --include="*.java" -l
```

Expected output (16 files):
```
AuthController.java, HomeController.java, EmployeeController.java,
ExpulsionController.java, CommonReferenceController.java,
ConversionController.java, CryptoInputController.java, InputController.java,
OutputController.java, CryptoOutputController.java, RequisitesController.java,
ReferenceController.java, CommissionsController.java, ...
```

- [ ] **Step 2: Update each web controller**

Web controllers fall into two categories:

**Category A — Simple type swap only** (principal is used for display/filtering but NOT passed to write service methods):
- `AuthController`
- `HomeController`
- `CommonReferenceController`
- `ReferenceController`
- `CommissionsController`

**Category B — Needs entity resolution** (calls write service methods that accept `Employee` parameter):
- `ConversionController` — calls `service.exchange(conversionForm, employee)` and `service.exchangeClient(conversionForm, employee)`
- `InputController` — calls `service.create(form, employee)`
- `OutputController` — calls `service.create(form, employee)`
- `CryptoInputController` — calls `service.create(form, employee)`
- `CryptoOutputController` — calls `service.create(form, employee)`
- `EmployeeController` — calls `service.create/update/deactivate/activate(form/entity, employee)`
- `ExpulsionController` — check if it calls any service with `employee` param
- `RequisitesController` — calls `bankRequisitesService.create(form, employee)` and similar

For **Category B**, inject `EmployeeRepository` into those controllers that don't already have it, and resolve the entity:

```java
// BEFORE
public ModelAndView post(@AuthenticationPrincipal Employee employee, ...) {
    service.create(form, employee);
}

// AFTER
public ModelAndView post(@AuthenticationPrincipal EmployeePrincipalDto principal, ...) {
    Employee employee = employeeRepository.findById(principal.getId())
            .orElseThrow(() -> new RuntimeException("Current user not found"));
    service.create(form, employee);
}
```

For controllers that already inject `EmployeeService`, prefer `employeeService.findById(principal.getId())` if a suitable method exists, to avoid adding a direct repository dependency to the controller.

- [ ] **Step 3: Verify compilation**

```bash
mvn compile -q 2>&1 | tail -5
```
Expected: `BUILD SUCCESS`

- [ ] **Step 4: Run all tests**

```bash
mvn test -q 2>&1 | tail -10
```
Expected: `BUILD SUCCESS`

- [ ] **Step 5: Commit**

```bash
git add src/main/java/kg/addtech/brokersclient/controller/web/
git commit -m "feat: web controllers — swap @AuthenticationPrincipal Employee to EmployeePrincipalDto"
```

---

## Task 16: Verification

- [ ] **Step 1: Run the verification grep**

No entity type should appear as a parameter annotation in `controller/api/`:

```bash
grep -rn \
  -e "@PathVariable\s\+[A-Z][a-zA-Z]*\s" \
  -e "@RequestParam\s\+[A-Z][a-zA-Z]*\s" \
  -e "@AuthenticationPrincipal\s\+Employee\b" \
  src/main/java/kg/addtech/brokersclient/controller/api/
```

Expected: zero matches

- [ ] **Step 2: Grep for any remaining entity imports in api controllers**

```bash
grep -rn "^import kg.addtech.brokersclient.entity\." \
  src/main/java/kg/addtech/brokersclient/controller/api/ \
  --include="*.java" | grep -v "// "
```

Acceptable remaining: only `import ...entity.XXX` used in `@QuerydslPredicate(root = XXX.class)`. Everything else is a violation.

- [ ] **Step 3: Run full test suite**

```bash
mvn test 2>&1 | tail -20
```
Expected: `BUILD SUCCESS`, all tests green

- [ ] **Step 4: Final commit**

```bash
git add .
git commit -m "chore: entity isolation from controllers complete — all API controllers use DTOs only"
```
