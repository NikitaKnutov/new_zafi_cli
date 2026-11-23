package kg.addtech.brokersclient.entity.security;

import kg.addtech.brokersclient.component.Selectable;
import kg.addtech.brokersclient.entity.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

@Getter
@Setter
@Entity
public class SecurityRole extends BaseEntity implements Serializable, Selectable {

    private static final long serialVersionUID = -4884852760501686700L;

    @NotNull
    private String title;

    @NotNull
    private String code;

    @ManyToMany
    @JoinTable(name = "m2m_security_sidebar_security_role",
            joinColumns = {@JoinColumn(name = "role_id")},
            inverseJoinColumns = {@JoinColumn(name = "sidebar_id")})
    private Set<SecuritySidebar> sidebars;


    @Override
    public String getSelectorId() {
        return String.valueOf(getId());
    }

    @Override
    public String getSelectorTitle() {
        return getTitle();
    }
}
