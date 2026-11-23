package kg.addtech.brokersclient.assembler.datatable;

import kg.addtech.brokersclient.assembler.datatable.base.DataTableResourceAssembler;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.resource.datatable.EmployeeResource;
import org.springframework.stereotype.Component;

@Component
public class EmployeeResourceAssembler extends DataTableResourceAssembler<Employee, EmployeeResource> {

    public EmployeeResourceAssembler() {
        super(EmployeeResource.class);
    }

    @Override
    public EmployeeResource toModel(Employee entity) {
        EmployeeResource resource = createModelWithId(entity.getId(), entity);
        resource.id = entity.getSelectorId();
        resource.setFullName(entity.getFullName());
        resource.setEmailAndPhone(String.format("%s / %s", entity.getEmail(), entity.getPhone()));
        resource.setPhysicalOrJur(entity.isPhysical() ? "Физическое лицо" : "Юридическое лицо");
        resource.setStatus(entity.getStatus().getSelectorTitle());
        return resource;
    }

}