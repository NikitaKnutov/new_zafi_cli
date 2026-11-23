package kg.addtech.brokersclient.entity.security;

import kg.addtech.brokersclient.entity.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotEmpty;

@Getter
@Setter
@Entity
public class SecuritySidebar extends BaseEntity {

    private static final long serialVersionUID = -1019415953873431601L;

    @NotEmpty
    private String title;

    private String icon;

    @NotEmpty
    private String uriPattern;

    @NotEmpty
    private String href;

    @NotEmpty
    private String countHref;

    private Integer position;

}
