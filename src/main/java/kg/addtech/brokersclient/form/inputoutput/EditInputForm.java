package kg.addtech.brokersclient.form.inputoutput;

import kg.addtech.brokersclient.entity.inputoutput.Input;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EditInputForm extends InputForm {


    public EditInputForm(Input input) {
        super(input);
    }
}
