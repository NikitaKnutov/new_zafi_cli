package kg.addtech.brokersclient.entity;

import com.querydsl.core.annotations.PropertyType;
import com.querydsl.core.annotations.QueryType;
import kg.addtech.brokersclient.component.Selectable;
import kg.addtech.brokersclient.entity.base.TimedEntity;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.entity.security.SecuritySidebar;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

@Getter
@Setter
@NoArgsConstructor
@Audited
@Entity
@Accessors(chain = true)
public class Employee extends TimedEntity implements UserDetails, Selectable {

    private static final long serialVersionUID = 2450947553087439883L;

    @NotNull
    private String email;

    @NotNull
    private String phone;

    @NotEmpty
    private String password;

    @Column(columnDefinition = "boolean default false")
    private boolean physical;

    @Column(columnDefinition = "boolean default false")
    private boolean juridical;

    @NotNull
    private String fullName;

    @Column(length = 50)
    private String contractNumber;

    @Column(length = 50)
    private String personalAccountNumber;

    @NotNull
    @ManyToOne
    @Audited(targetAuditMode = NOT_AUDITED)
    private CommonReference status;

    @ManyToOne
    @Audited(targetAuditMode = NOT_AUDITED)
    private Attachment anketa;

    @Column(columnDefinition = "boolean default false")
    private boolean enabled;

    private LocalDateTime passwordExpirationTime;

    @NotNull
    @Audited(targetAuditMode = NOT_AUDITED)
    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private SecurityRole role;

    @NotAudited
    @ManyToMany
    @JoinTable(name = "m2m_employee_security_role",
            joinColumns = {@JoinColumn(name = "employee_id")},
            inverseJoinColumns = {@JoinColumn(name = "security_role_id")})
    private Set<SecurityRole> roles;

    @Transient
    private Collection<SecuritySidebar> sSidebars = new ArrayList<>();

    @Transient
    private Set<SecurityRole> sRoles = new HashSet<>();

    @Transient
    private Collection<? extends GrantedAuthority> sAuthorities = new HashSet<>();

    /**
     * QueryDsl
     * Поиск сотрудников по роли
     */
    @Transient
    @QueryType(PropertyType.STRING)
    private String qRole;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return sAuthorities;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public String getSelectorId() {
        return String.valueOf(getId());
    }

    @Override
    public String getSelectorTitle() {
        return String.format("%s %s", email, fullName);
    }

    public boolean hasRole(String role) {
        if (sAuthorities != null && sAuthorities.stream().anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(role))) {
            return true;
        }
        if (this.role != null && role.equals(this.role.getCode())) {
            return true;
        }
        return roles != null && roles.stream().anyMatch(securityRole -> role.equals(securityRole.getCode()));
    }
}
