package kg.addtech.brokersclient.resource.datatable;

import kg.addtech.brokersclient.resource.datatable.base.BaseResource;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReferenceResource extends BaseResource {

    private String type;

    private String code;

    private String title;

    private String status;

}
