package kg.addtech.brokersclient.form.requisites;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.Set;

@Data
@NoArgsConstructor
public class CryptoRequisitesForm {

    @NotNull
    String addressCrypto;

    @NotNull
    CommonReference network;

    @NotNull
    CommonReference cryptoType;

    @NotNull
    Set<CommonReference> currency;

    String comment;


    public CryptoRequisitesForm(CryptoRequisites entity) {
        if (Objects.nonNull(entity)) {
            this.addressCrypto = entity.getAddressCrypto();
            this.network = entity.getNetwork();
            this.cryptoType = entity.getCryptoType();
            this.currency = entity.getCurrency();
            this.comment = entity.getComment();
        }
    }
}
