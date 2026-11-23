package kg.addtech.brokersclient.resource.datatable;

import kg.addtech.brokersclient.resource.datatable.base.BaseResource;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeResource extends BaseResource {

    private String fullName;
    private String emailAndPhone;
    private String physicalOrJur;
    private String status;

}
