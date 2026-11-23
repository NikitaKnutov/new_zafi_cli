package kg.addtech.brokersclient.form;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.util.MoneyValue;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BankAccountForm {

    CommonReference currency;
    String sum;
    String availableSum;
    String blockedSum;
    Long requisitesId;

    // Конструктор для Hibernate запроса (с 5 параметрами)
    public BankAccountForm(CommonReference currency, BigDecimal sum, BigDecimal availableSum, BigDecimal blockedSum, Long requisitesId) {
        this.currency = currency;
        this.requisitesId = requisitesId;
        this.sum = MoneyValue.formatDisplay(sum);
        this.availableSum = MoneyValue.formatDisplay(availableSum);
        this.blockedSum = MoneyValue.formatDisplay(blockedSum);
    }

    // Существующий конструктор (с 4 параметрами)
    public BankAccountForm(CommonReference currency, BigDecimal sum, BigDecimal availableSum, BigDecimal blockedSum) {
        this(currency, sum, availableSum, blockedSum, null);
    }
}
