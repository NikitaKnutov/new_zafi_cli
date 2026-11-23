package kg.addtech.brokersclient.assembler.datatable;

import kg.addtech.brokersclient.assembler.datatable.base.DataTableResourceAssembler;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.resource.datatable.ReferenceResource;
import org.springframework.stereotype.Component;

@Component
public class CommonReferenceResourceAssembler extends DataTableResourceAssembler<CommonReference, ReferenceResource> {

    public CommonReferenceResourceAssembler() {
        super(ReferenceResource.class);
    }

    @Override
    public ReferenceResource toModel(CommonReference entity) {
        ReferenceResource resource = createModelWithId(entity.getId(), entity);

        resource.id = entity.getId().toString();

        resource.setType(entity.getType().getSelectorTitle());
        resource.setCode(entity.getCode());
        resource.setTitle(entity.getTitle());
        resource.setStatus(entity.isEnabled() ? "Активен" : "Не активен");
        return resource;
    }

}