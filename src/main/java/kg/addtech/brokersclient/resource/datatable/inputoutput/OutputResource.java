package kg.addtech.brokersclient.resource.datatable.inputoutput;

import kg.addtech.brokersclient.resource.datatable.base.BaseResource;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
public class OutputResource extends BaseResource {
    String contractNumber;
    String client;
    String bill;
    String sum;
    String currency;
    String brokerBankDetails;
    String attachment;
    String comment;
    String brokerageCommission;
    String totalSum;
    String purse;
    String pdfLink;
}
