package kg.addtech.brokersclient.form;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.util.MoneyValue;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DistillationForm {


    BankRequisites currentRequisites;
    CryptoRequisites currentCryptoRequisites;
    @NonNull
    Employee currentClient;
    @NonNull
    CommonReference currentCurrency;
    @NonNull
    String currentSum;


    BankRequisites targetRequisites;
    CryptoRequisites targetCryptoRequisites;
    @NonNull
    Employee targetClient;
    @NonNull
    CommonReference targetCurrency;
    @NonNull
    String targetSum;


    public DistillationForm(@NonNull BankRequisites currentRequisites, @NonNull Employee currentClient, @NonNull CommonReference currentCurrency) {
        this.currentRequisites = currentRequisites;
        this.currentClient = currentClient;
        this.currentCurrency = currentCurrency;
    }

    public DistillationForm(@NonNull CryptoRequisites cryptoRequisites, @NonNull Employee currentClient, @NonNull CommonReference currentCurrency) {
        this.currentCryptoRequisites = cryptoRequisites;
        this.currentClient = currentClient;
        this.currentCurrency = currentCurrency;
    }

    public BigDecimal getCurrentSumAmount() {
        return MoneyValue.parse(currentSum);
    }

    public BigDecimal getTargetSumAmount() {
        return MoneyValue.parse(targetSum);
    }
}
