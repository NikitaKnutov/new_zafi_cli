package kg.addtech.brokersclient.resource.datatable.requisites;

import kg.addtech.brokersclient.resource.datatable.base.BaseResource;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CryptoRequisitesResource extends BaseResource {

    String addressCrypto;

    String network;

    String cryptoType;

    String comment;

    String currency;

}
