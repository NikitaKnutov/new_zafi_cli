package kg.addtech.brokersclient.form.employee;

import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@Data
public class UpdatePasswordForm {

    @NotEmpty
    private String email;

    @NotEmpty
    private String oldPassword;

    @NotEmpty
    @Size(min = 3)
    private String newPassword;

    @NotEmpty
    @Size(min = 3)
    private String confirmPassword;

}
