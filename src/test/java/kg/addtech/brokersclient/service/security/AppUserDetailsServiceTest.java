package kg.addtech.brokersclient.service.security;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppUserDetailsServiceTest {

    @Mock
    private EmployeeService employeeService;
    @Mock
    private CommonReferenceService commonReferenceService;

    @InjectMocks
    private AppUserDetailsService service;

    private CommonReference activeStatus;

    @BeforeEach
    void setUp() {
        // @PostConstruct init() does NOT fire under MockitoExtension.
        // BaseEntity.equals() compares by id: id==null causes NPE inside equals().
        // We MUST set a non-null id before injecting.
        activeStatus = new CommonReference();
        ReflectionTestUtils.setField(activeStatus, "id", 1L);
        ReflectionTestUtils.setField(service, "status", activeStatus);
        // "status" matches the private field name in AppUserDetailsService.
        // If that field is renamed, update this string accordingly.
    }

    private Employee buildEmployee(String email, CommonReference status) {
        Employee employee = new Employee();
        employee.setEmail(email);
        employee.setPassword("hashed");
        employee.setStatus(status);
        SecurityRole role = new SecurityRole();
        ReflectionTestUtils.setField(role, "id", 1L);
        role.setCode("ROLE_CLIENT");
        role.setSidebars(new HashSet<>());
        employee.setRole(role);
        employee.setRoles(new HashSet<>());
        return employee;
    }

    @Test
    void loadUserByUsername_existingActiveUser_shouldReturnUserDetails() {
        // Use SAME instance as activeStatus — BaseEntity.equals() short-circuits on reference identity
        Employee employee = buildEmployee("test@example.com", activeStatus);
        when(employeeService.findByEmailOrPhone("test@example.com")).thenReturn(employee);

        var result = service.loadUserByUsername("test@example.com");

        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("test@example.com");
        assertThat(result.getAuthorities()).isNotEmpty();
        assertThat(result.getAuthorities())
                .extracting("authority")
                .contains("ROLE_CLIENT");
    }

    @Test
    void loadUserByUsername_unknownEmail_shouldThrowUsernameNotFoundException() {
        when(employeeService.findByEmailOrPhone("unknown@example.com")).thenReturn(null);

        assertThatThrownBy(() -> service.loadUserByUsername("unknown@example.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void loadUserByUsername_disabledUser_shouldThrowDisabledException() {
        // Different CommonReference with id=2L — BaseEntity.equals() returns false (1L != 2L)
        CommonReference inactiveStatus = new CommonReference();
        ReflectionTestUtils.setField(inactiveStatus, "id", 2L);
        Employee employee = buildEmployee("disabled@example.com", inactiveStatus);
        when(employeeService.findByEmailOrPhone("disabled@example.com")).thenReturn(employee);

        assertThatThrownBy(() -> service.loadUserByUsername("disabled@example.com"))
                .isInstanceOf(DisabledException.class);
    }
}
