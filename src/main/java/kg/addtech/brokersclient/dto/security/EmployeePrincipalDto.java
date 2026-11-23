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
        return authorities != null && authorities.stream().anyMatch(a -> a.getAuthority().equals(role));
    }
}
