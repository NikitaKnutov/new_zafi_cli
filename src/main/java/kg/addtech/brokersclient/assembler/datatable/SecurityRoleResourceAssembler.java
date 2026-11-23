package kg.addtech.brokersclient.assembler.datatable;

import kg.addtech.brokersclient.assembler.datatable.base.DataTableResourceAssembler;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.resource.datatable.SecurityRoleResource;
import org.springframework.stereotype.Component;

@Component
public class SecurityRoleResourceAssembler extends DataTableResourceAssembler<SecurityRole, SecurityRoleResource> {

    public SecurityRoleResourceAssembler() {
        super(SecurityRoleResource.class);
    }

    @Override
    public SecurityRoleResource toModel(SecurityRole entity) {
        SecurityRoleResource resource = createModelWithId(entity.getId(), entity);

        resource.id = String.format("<a href='/security/role/%d/edit'>%d</a>", entity.getId(), entity.getId());

        resource.setTitle(entity.getTitle());
        resource.setCode(entity.getCode());

        return resource;
    }

}