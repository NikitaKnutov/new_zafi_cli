package kg.addtech.brokersclient.form.employee;

import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class ChangePasswordForm {

    @NotNull
    private Long id;

    @NotEmpty
    @Size(min = 3)
    private String newPassword;

    @NotEmpty
    @Size(min = 3)
    private String confirmPassword;

}
