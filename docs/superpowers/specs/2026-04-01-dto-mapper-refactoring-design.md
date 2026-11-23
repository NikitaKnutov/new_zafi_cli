# Design: Entity Isolation from Controllers — DTO & Mapper Refactoring

**Date:** 2026-04-01
**Status:** Approved
**Scope:** API controllers (`controller/api/`), `AppUserDetailsService`, and `@AuthenticationPrincipal` in web controllers

---

## Problem Statement

Entity classes (`Employee`, `Input`, `Conversion`, etc.) currently appear in controller method signatures in three ways:

1. `@AuthenticationPrincipal Employee employee` — JPA entity stored in SecurityContext and received directly in controllers
2. `@RequestParam("id") Employee` / `@PathVariable Attachment attachment` — Spring's DomainClassConverter resolves entity from DB directly into controller parameter
3. `Page<Employee>` returned by services and passed to assemblers inside controllers

This causes two categories of risk:
- **Architectural**: business/persistence layer leaks into the presentation layer
- **Technical**: `Employee` is a JPA entity held in SecurityContext between requests in a detached state, which is a source of `LazyInitializationException` and unintended DB hits from controllers

---

## Goals

- No entity class (annotated with `@Entity`) appears as a parameter type, return type, or local variable in any API controller
- `@QuerydslPredicate(root = SomeEntity.class)` is acceptable — it is an infrastructure annotation, not an entity object
- Web controllers (`controller/web/`) are out of scope **except** for the mechanical `@AuthenticationPrincipal Employee` → `@AuthenticationPrincipal EmployeePrincipalDto` swap, which is required because SecurityContext will hold a new type

---

## Chosen Approach

**Variant 2 — MapStruct for new layers, existing Assemblers stay.**

- MapStruct is used for `AttachmentDto` (new simple DTO, no HATEOAS, no assembler exists)
- Existing `assembler/` classes are not rewritten — their logic is unchanged
- `EmployeePrincipalDto` is built manually in `AppUserDetailsService` (business logic requires manual construction — see Section 2)
- Assembler calls move from controllers into services
- Services return DTOs; controllers become thin pass-through handlers
- All query-path service methods are `@Transactional(readOnly = true)` — entities stay inside the transaction boundary

---

## Architecture

### Layer boundaries after refactoring

```
Controller
  │  receives:  @RequestBody DTOs, @RequestParam/@PathVariable primitives,
  │             @AuthenticationPrincipal EmployeePrincipalDto
  │  returns:   Resource DTOs, byte[], ResponseEntity<InputStreamResource>
  │
  ▼
Service  (@Transactional(readOnly = true) for queries)
  │  receives:  primitives, DTOs, Predicate (QueryDSL), TableRequestData
  │  uses:      Repository (entities), Assembler or Mapper (entity → DTO)
  │  returns:   Resource DTOs / simple DTOs
  │
  ▼
Repository → Entity (JPA)
```

Entities never cross the Service → Controller boundary.

---

## Section 1: MapStruct Dependency

MapStruct is used in this refactoring for `AttachmentMapper` (see Section 4).

Add to `pom.xml` dependencies:

```xml
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct</artifactId>
    <version>1.5.5.Final</version>
</dependency>
```

Add to `maven-compiler-plugin` annotation processor paths (order matters — Lombok before MapStruct):

```xml
<annotationProcessorPaths>
    <path>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <version>${lombok.version}</version>
        <!-- version is provided by the Spring Boot parent BOM; currently 1.18.28 -->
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
```

---

## Section 2: Security Layer — EmployeePrincipalDto

### Why not MapStruct here

`AppUserDetailsService.loadUserByUsername` contains business logic that cannot live in a mapper:
- Status validation (`throw new DisabledException(...)`)
- Combining `employee.getRole()` (single) + `employee.getRoles()` (set) into one authority set
- Building and sorting `sSidebars` from roles

`EmployeePrincipalDto` is therefore built manually with a builder.

### New file: `dto/security/EmployeePrincipalDto.java`

```java
@Getter
@Builder
public class EmployeePrincipalDto implements UserDetails, Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private String password;
    private boolean enabled;                                      // mapped from Employee.enabled
    private Collection<? extends GrantedAuthority> authorities;   // combined role + roles
    private Collection<SecuritySidebar> sidebars;                 // needed by web templates

    @Override public boolean isEnabled()               { return enabled; }
    @Override public boolean isAccountNonExpired()     { return true; }  // matches Employee impl
    @Override public boolean isAccountNonLocked()      { return true; }  // matches Employee impl
    @Override public boolean isCredentialsNonExpired() { return true; }  // matches Employee impl
    @Override public String  getUsername()             { return email; }
}
```

> `Serializable` is required because `EmployeePrincipalDto` lives in `HttpSession` / Spring Session. Without it, session persistence and replication will throw `NotSerializableException` at runtime.
>
> `isAccountNonExpired`, `isAccountNonLocked`, `isCredentialsNonExpired` are hardcoded `true` because the existing `Employee` implementation returns the same unconditionally.
>
> `SecuritySidebar` is included because web templates access `principal.sidebars` for navigation. It is read-only reference data loaded once at login. `SecuritySidebar` extends `BaseEntity` which implements `java.io.Serializable` (with `serialVersionUID`), so the session serialization requirement is satisfied without creating a separate `SecuritySidebarDto`.

### Modified file: `AppUserDetailsService.java`

Replace `return employee` with manual `EmployeePrincipalDto` construction. All existing validation logic stays unchanged:

```java
@Override
@Transactional
public UserDetails loadUserByUsername(String username) {
    Employee employee = employeeService.findByEmailOrPhone(username);

    if (employee == null)
        throw new UsernameNotFoundException(...);
    if (!employee.getStatus().equals(status))
        throw new DisabledException(...);

    // Defensive copy — avoids dirty-flush of the @ManyToMany persistent collection
    Set<SecurityRole> roles = new HashSet<>(employee.getRoles());
    roles.add(employee.getRole());

    Collection<GrantedAuthority> authorities = roles.stream()
        .map(SecurityRole::getCode)
        .map(SimpleGrantedAuthority::new)
        .collect(Collectors.toList());

    List<SecuritySidebar> sidebars = roles.stream()
        .flatMap(r -> r.getSidebars().stream())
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
```

> `new HashSet<>(employee.getRoles())` creates a defensive copy. The original code called `.add()` on the live `@ManyToMany` collection, which Hibernate could flush as a spurious write.
>
> `employee.getRoles()` is a lazy association, safely resolved here because `AppUserDetailsService` is `@Transactional`.

### Change in all controllers (api + web)

```java
// Before
@AuthenticationPrincipal Employee employee

// After
@AuthenticationPrincipal EmployeePrincipalDto principal
```

This is a **mechanical type swap** in web controllers — no other changes to web controller logic.

---

## Section 3: Service Layer — Assemblers Move In, Services Return DTOs

### Transaction boundary

When assembler calls move into service methods, those methods must have an active transaction to safely resolve any lazy associations the assembler may access. All query-path service methods involved in this refactoring must be annotated `@Transactional(readOnly = true)`. No write operations are introduced by this refactoring.

The following services are confirmed to have their query methods wrapped in `@Transactional(readOnly = true)` as part of this change:

| Service | Required annotation |
|---------|-------------------|
| `EmployeeService` | `@Transactional(readOnly = true)` on `findAllAsTable`, `getById` |
| `InputService` | `@Transactional(readOnly = true)` on table and view methods |
| `OutputService` | `@Transactional(readOnly = true)` on table and view methods |
| `CryptoInputService` | `@Transactional(readOnly = true)` on table and view methods |
| `CryptoOutputService` | `@Transactional(readOnly = true)` on table and view methods |
| `ConversionsService` | `@Transactional(readOnly = true)` on table and count methods |
| `RequisitesService` | `@Transactional(readOnly = true)` on table and view methods |
| `CommonReferenceService` | `@Transactional(readOnly = true)` on query methods |

If a service class is already annotated with `@Transactional` at class level, individual method annotations are not required — verify during implementation.

### Pattern change

Assemblers are injected into services. Service methods return Resource DTOs directly. The controller no longer holds any local variable of entity type.

**Service — before:**
```java
// Entity returned, assembler called in controller
public Page<Employee> findAll(Predicate predicate, Pageable pageable, Employee employee) { ... }
```

**Service — after:**
```java
@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository repository;
    private final EmployeeResourceAssembler assembler; // moved from controller

    @Transactional(readOnly = true)
    public TableResource<EmployeeResource> findAllAsTable(
            Predicate predicate,
            TableRequestData requestData,
            EmployeePrincipalDto principal) {
        Page<Employee> page = repository.findAll(predicate, requestData.getPageable(), principal.getId());
        return assembler.toTableResource(page, requestData);
    }

    @Transactional(readOnly = true)
    public EmployeeViewResource getById(Long id) {
        Employee employee = repository.findById(id).orElseThrow(...);
        return assembler.toResource(employee);
    }
}
```

**Controller — after:**
```java
@PostMapping("/table")
public TableResource<EmployeeResource> employees(
        @AuthenticationPrincipal EmployeePrincipalDto principal,
        @QuerydslPredicate(root = Employee.class) Predicate predicate,
        @RequestBody TableRequestData requestData) {
    return employeeService.findAllAsTable(predicate, requestData, principal);
}

@GetMapping
public EmployeeViewResource employee(@RequestParam Long id) {
    return employeeService.getById(id);
}
```

### @RequestParam / @PathVariable entity resolution

Spring's `DomainClassConverter` currently resolves path/request parameters directly to entities. All such parameters become primitive IDs, and services resolve entities internally.

---

## Section 4: AttachmentControllerApi — Special Case

`AttachmentControllerApi` differs from all other API controllers: there is no existing `Assembler` for `Attachment`, and the controller accesses entity fields directly to serve file downloads.

**Current entity usages:**
```java
@PathVariable Attachment attachment   // DomainClassConverter resolves entity
attachment.getUid()                   // direct field access in controller
attachment.getOriginalFilename()      // direct field access in controller
Attachment a = service.findByUid(uid) // local entity variable
```

**Fix:** introduce `AttachmentDto` + `AttachmentMapper` (MapStruct).

### New file: `dto/AttachmentDto.java`

```java
@Getter
@Builder
public class AttachmentDto {
    private Long id;
    private String uid;
    private String originalFilename;
}
```

### New file: `mapper/AttachmentMapper.java`

```java
@Mapper(componentModel = "spring")
public interface AttachmentMapper {
    AttachmentDto toDto(Attachment attachment);
}
```

### Modified: `AttachmentService`

Two methods are affected:

- `findByUid(String uid)` — already exists; modified to return `AttachmentDto` (inject `AttachmentMapper`, map before returning)
- `findById(Long id)` — new method; loads `Attachment` by id from repository, maps to `AttachmentDto` via `AttachmentMapper`

### Modified: `AttachmentControllerApi` — after

```java
@GetMapping("/img/{attachmentId}/{uid}")
public ResponseEntity<InputStreamResource> getImage(
        @PathVariable Long attachmentId,
        @PathVariable String uid) {
    AttachmentDto attachment = attachmentService.findById(attachmentId);
    if (!attachment.getUid().equals(uid)) {
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
    // file serving logic unchanged
}

@GetMapping("/{uid}")
public HttpEntity<byte[]> getFile(@PathVariable String uid, HttpServletResponse response) {
    AttachmentDto attachment = attachmentService.findByUid(uid);
    // uses attachment.getOriginalFilename() — same as before, but from DTO
}
```

---

## Section 5: Hibernate Envers

This refactoring touches only **read paths** (query methods, assembler calls). No entity write operations (`save`, `delete`, `update`) are modified. Hibernate Envers tracks revision history on entity mutations — those code paths are unchanged and are not affected.

---

## Section 6: What Does Not Change

| Component | Status |
|-----------|--------|
| `resource/` DTOs | Unchanged |
| `assembler/` classes | Unchanged (logic stays, call site moves to service) |
| `form/` web form DTOs | Unchanged |
| `@QuerydslPredicate(root = X.class)` | Stays in controllers (infrastructure annotation) |
| `repository/`, `configuration/`, `validator/` | Not touched |
| Web controller business logic | Unchanged (only `@AuthenticationPrincipal` type swap) |

---

## Files Changed Summary

| File / Package | Action |
|----------------|--------|
| `pom.xml` | Add MapStruct dependency + annotation processor |
| `dto/security/EmployeePrincipalDto.java` | Create new |
| `dto/AttachmentDto.java` | Create new |
| `mapper/AttachmentMapper.java` | Create new (MapStruct) |
| `AppUserDetailsService.java` | Build and return `EmployeePrincipalDto`; defensive copy for roles |
| `AttachmentService.java` | Inject `AttachmentMapper`; return `AttachmentDto` from query methods |
| `controller/api/**` (9 files) | Replace `Employee` params with `EmployeePrincipalDto` / primitives |
| `controller/web/**` | Replace `@AuthenticationPrincipal Employee` with `EmployeePrincipalDto` only |
| `service/*Service.java` (8 services) | Inject assemblers, add/modify methods to return DTOs, annotate `@Transactional(readOnly = true)` |

---

## Success Criteria

- Zero occurrences of entity classes as method parameters or local variables in `controller/api/`
- `SecurityContext` holds `EmployeePrincipalDto`, not `Employee`
- All existing API behaviour is preserved (same responses, same filtering)
- Project compiles and tests pass

**Post-implementation verification — run this grep:**

```bash
grep -rn \
  -e "@PathVariable\s\+[A-Z][a-zA-Z]*\s" \
  -e "@RequestParam\s\+[A-Z][a-zA-Z]*\s" \
  -e "@AuthenticationPrincipal\s\+Employee\b" \
  src/main/java/kg/addtech/brokersclient/controller/api/
```

A clean codebase produces zero matches. Any remaining entity type in a parameter annotation indicates an unresolved case.
