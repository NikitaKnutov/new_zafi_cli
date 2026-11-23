package kg.addtech.brokersclient.form.requisites;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.util.MoneyValue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DetailsAccountForm {

    String sum;

    Employee employee;

    public DetailsAccountForm(BigDecimal sum, Employee employee) {
        this.sum = MoneyValue.formatDisplay(sum);
        this.employee = employee;
    }

    public BigDecimal getSumAmount() {
        return MoneyValue.parse(sum);
    }
}
