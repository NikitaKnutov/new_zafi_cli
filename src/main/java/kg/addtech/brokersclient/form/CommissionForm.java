package kg.addtech.brokersclient.form;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.util.MoneyValue;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CommissionForm {

    @NotNull
    CommonReference type;

    @NotNull
    Double percent;

    @NotNull
    String commissionSum;

    @NotNull
    String comment;

    @NotNull
    Boolean brokersCommission;

    public BigDecimal getCommissionSumAmount() {
        return MoneyValue.parse(commissionSum);
    }

}
