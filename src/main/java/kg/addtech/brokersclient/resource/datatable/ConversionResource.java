package kg.addtech.brokersclient.resource.datatable;

import kg.addtech.brokersclient.resource.datatable.base.BaseResource;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConversionResource extends BaseResource {

    String createdAt;
    String currentCurrency;
    String targetCurrency;
    String sum;
    String exchangeRate;
    String resultSum;
    String createdBy;

}
