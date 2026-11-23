package kg.addtech.brokersclient.form.inputoutput;

import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.form.CommissionForm;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EditCryptoOutputForm extends CryptoOutputForm {

    @NotNull
    List<CommissionForm> commissionForms;


    public EditCryptoOutputForm(Output entity) {
        super(entity);
        commissionForms = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            commissionForms.add(new CommissionForm());
        }
    }
}
