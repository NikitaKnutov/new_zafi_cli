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
public class AdminBankAccountForm {

    CommonReference currency;
    CommonReference bank;
    String sum;

    public BigDecimal getSumAmount() {
        return MoneyValue.parse(sum);
    }

}
