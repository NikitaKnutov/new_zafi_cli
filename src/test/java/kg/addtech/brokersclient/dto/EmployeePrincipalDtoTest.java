package kg.addtech.brokersclient.dto;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
    void isSerializable() throws Exception {
        EmployeePrincipalDto original = EmployeePrincipalDto.builder()
                .id(1L)
                .email("test@test.com")
                .enabled(true)
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
                .build();

        byte[] bytes;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(original);
            bytes = bos.toByteArray();
        }

        EmployeePrincipalDto deserialized;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            deserialized = (EmployeePrincipalDto) ois.readObject();
        }

        assertEquals(original.getId(), deserialized.getId());
        assertEquals(original.getEmail(), deserialized.getEmail());
        assertEquals(original.isEnabled(), deserialized.isEnabled());
    }
}
