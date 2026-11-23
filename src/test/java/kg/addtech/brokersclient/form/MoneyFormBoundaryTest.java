package kg.addtech.brokersclient.form;

import kg.addtech.brokersclient.form.inputoutput.CryptoInputForm;
import kg.addtech.brokersclient.form.inputoutput.CryptoOutputForm;
import kg.addtech.brokersclient.form.inputoutput.InputForm;
import kg.addtech.brokersclient.form.inputoutput.OutputForm;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyFormBoundaryTest {

    @Test
    void moneyFieldsAreStringsOnHttpBoundary() throws NoSuchFieldException {
        Map<Class<?>, String[]> fieldsByForm = Map.of(
                InputForm.class, new String[]{"sum"},
                CryptoInputForm.class, new String[]{"sum"},
                OutputForm.class, new String[]{"sum", "brokerageCommission", "otherCommission", "totalSum", "totalCommission"},
                CryptoOutputForm.class, new String[]{"sum", "brokerageCommission", "otherCommission", "totalSum", "totalCommission"},
                ConversionForm.class, new String[]{"currentSum", "exchangeRate", "resultSum"},
                DistillationForm.class, new String[]{"currentSum", "targetSum"},
                CommissionForm.class, new String[]{"commissionSum"},
                AdminBankAccountForm.class, new String[]{"sum"}
        );

        for (Map.Entry<Class<?>, String[]> entry : fieldsByForm.entrySet()) {
            for (String fieldName : entry.getValue()) {
                Field field = entry.getKey().getDeclaredField(fieldName);
                assertThat(field.getType())
                        .as("%s.%s", entry.getKey().getSimpleName(), fieldName)
                        .isEqualTo(String.class);
            }
        }
    }

    @Test
    void inputOutputFormsParseTextAmountsInsideApplication() {
        assertThat(new InputForm().setSum("10,25").getSumAmount())
                .isEqualByComparingTo(new BigDecimal("10.25"));
        assertThat(new CryptoInputForm().setSum("0,00000001").getSumAmount())
                .isEqualByComparingTo(new BigDecimal("0.00000001"));
        assertThat(new OutputForm()
                .setSum("10,25")
                .setBrokerageCommission("1,25")
                .setOtherCommission("2,25")
                .setTotalSum("7,75")
                .setTotalCommission("3,50")
                .getTotalCommissionAmount())
                .isEqualByComparingTo(new BigDecimal("3.50"));
        assertThat(new CryptoOutputForm()
                .setSum("10,00000001")
                .setTotalSum("9,99999999")
                .getTotalSumAmount())
                .isEqualByComparingTo(new BigDecimal("9.99999999"));
    }

    @Test
    void conversionAndDistillationFormsParseTextAmountsInsideApplication() {
        assertThat(new ConversionForm()
                .setCurrentSum("100,50")
                .setExchangeRate("0,93")
                .setResultSum("93,465")
                .getExchangeRateAmount())
                .isEqualByComparingTo(new BigDecimal("0.93"));
        DistillationForm distillationForm = new DistillationForm();
        distillationForm.setCurrentSum("100,50");
        distillationForm.setTargetSum("100,50");
        assertThat(distillationForm.getCurrentSumAmount())
                .isEqualByComparingTo(new BigDecimal("100.50"));

        CommissionForm commissionForm = new CommissionForm();
        commissionForm.setCommissionSum("1,25");
        assertThat(commissionForm.getCommissionSumAmount())
                .isEqualByComparingTo(new BigDecimal("1.25"));
    }
}
