package kg.addtech.brokersclient.resource.datatable.requisites;

import kg.addtech.brokersclient.resource.datatable.base.BaseResource;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BankRequisitesResource extends BaseResource {

    String currentAccount;

    String currency;

    String biq;

    String bankName;

    String swiftCode;

    String activityStatus;

    String comment;

}
