package kg.addtech.brokersclient.form;

import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.enumerated.ConversionType;
import kg.addtech.brokersclient.util.MoneyValue;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConversionForm {

    @NotNull
    CommonReference currentCurrency;

    @NotNull
    CommonReference targetCurrency;

    @NotNull
    String currentSum;

    String exchangeRate;

    String resultSum;

    BankRequisites currentBankRequisites;

    CryptoRequisites currentCryptoRequisites;

    BankRequisites targetBankRequisites;

    CryptoRequisites targetCryptoRequisites;

    Map<String, String> firstRadio = Map.of(
            "true", "Валюта",
            "false", "Крипта");

    Map<String, String> secondRadio = Map.of(
            "true", "Валюта",
            "false", "Крипта");

    String type;

    @NotNull
    Boolean currentIsCrypto = false;

    @NotNull
    Boolean targetIsCrypto = false;

    @NotNull
    Boolean reverseExchangeRate = false;

    String commissionSource;

    Boolean exchangeRateRequired = false;

    Map<String, String> commissionSourceOptions = Map.of(
            ConversionType.CURRENT.name(), "Исходной суммы",
            ConversionType.TARGET.name(), "Полученной суммы");

    Boolean marketRate;

    public ConversionForm(Conversion conversion) {
        this.currentCurrency = conversion.getCurrentCurrency();
        this.targetCurrency = conversion.getTargetCurrency();
        this.exchangeRate = MoneyValue.format(conversion.getExchangeRate());
        this.resultSum = MoneyValue.format(conversion.getResultSum());
        this.currentSum = MoneyValue.format(conversion.getSum());
        this.currentBankRequisites = conversion.getCurrentBankRequisites();
        this.currentCryptoRequisites = conversion.getCurrentCryptoRequisites();
        this.targetBankRequisites = conversion.getTargetBankRequisites();
        this.targetCryptoRequisites = conversion.getTargetCryptoRequisites();
        this.currentIsCrypto = conversion.getCurrentIsCrypto();
        this.targetIsCrypto = conversion.getTargetIsCrypto();
        this.marketRate = conversion.getMarketRate();
        this.reverseExchangeRate = conversion.getReverseExchangeRate();
        this.commissionSource = conversion.getCommissionSource() != null
                ? conversion.getCommissionSource().name()
                : null;
    }

    public BigDecimal getCurrentSumAmount() {
        return MoneyValue.parse(currentSum);
    }

    public BigDecimal getExchangeRateAmount() {
        return MoneyValue.parse(exchangeRate);
    }

    public BigDecimal getResultSumAmount() {
        return MoneyValue.parse(resultSum);
    }
}
