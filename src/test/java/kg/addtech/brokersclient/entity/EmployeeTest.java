package kg.addtech.brokersclient.entity;

import kg.addtech.brokersclient.entity.security.SecurityRole;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeeTest {

    @Test
    void hasRole_checksPersistentPrimaryRole() {
        SecurityRole adminRole = new SecurityRole();
        adminRole.setCode("ROLE_ADMIN");

        Employee employee = new Employee();
        employee.setRole(adminRole);

        assertThat(employee.hasRole("ROLE_ADMIN")).isTrue();
        assertThat(employee.hasRole("ROLE_CLIENT")).isFalse();
    }

    @Test
    void hasRole_checksPersistentAdditionalRoles() {
        SecurityRole adminRole = new SecurityRole();
        adminRole.setCode("ROLE_ADMIN");

        Employee employee = new Employee();
        employee.setRoles(Set.of(adminRole));

        assertThat(employee.hasRole("ROLE_ADMIN")).isTrue();
    }
}
