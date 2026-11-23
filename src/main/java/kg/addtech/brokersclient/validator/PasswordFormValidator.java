package kg.addtech.brokersclient.validator;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.form.employee.ChangePasswordForm;
import kg.addtech.brokersclient.form.employee.UpdatePasswordForm;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import jakarta.validation.constraints.NotNull;

@Component
public class PasswordFormValidator implements Validator {

    private final EmployeeService employeeService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public PasswordFormValidator(
            EmployeeService employeeService,
            PasswordEncoder passwordEncoder
    ) {
        this.employeeService = employeeService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public boolean supports(@NotNull Class<?> aClass) {
        return UpdatePasswordForm.class.isAssignableFrom(aClass) || ChangePasswordForm.class.isAssignableFrom(aClass);
    }

    @Override
    public void validate(Object o, @NotNull Errors errors) {
        if (o instanceof UpdatePasswordForm) {
            UpdatePasswordForm form = (UpdatePasswordForm) o;

            Employee employee = employeeService.findByEmail(form.getEmail());
            if (employee == null) {
                errors.rejectValue("email", "not-found");
            } else {
                if (!passwordEncoder.matches(form.getOldPassword(), employee.getPassword())) {
                    errors.rejectValue("oldPassword", "not-matches");
                }

                if (!form.getNewPassword().equals(form.getConfirmPassword())) {
                    errors.rejectValue("confirmPassword", "not-matches");
                }
            }
        } else if (o instanceof ChangePasswordForm) {
            ChangePasswordForm form = (ChangePasswordForm) o;

            if (!form.getNewPassword().equals(form.getConfirmPassword())) {
                errors.rejectValue("confirmPassword", "not-matches");
            }
        }
    }

}
