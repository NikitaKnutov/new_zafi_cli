package kg.addtech.brokersclient.validator;

import kg.addtech.brokersclient.form.employee.EmployeeForm;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import jakarta.validation.constraints.NotNull;
import java.util.Objects;

@Component
public class EmployeeFormValidator implements Validator {

    private final EmployeeService employeeService;

    @Autowired
    public EmployeeFormValidator(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Override
    public boolean supports(@NotNull Class<?> aClass) {
        return EmployeeForm.class.isAssignableFrom(aClass);
    }

    @Override
    public void validate(Object o, @NotNull Errors errors) {
        final EmployeeForm form = (EmployeeForm) o;

        // Null-check before isEmpty(); order was reversed before and could NPE
        // when password was null. Use Objects.equals for the password/confirmation
        // comparison so null on either side is handled safely.
        if (Objects.isNull(form.getId()) && (Objects.isNull(form.getPassword()) || form.getPassword().isEmpty())) {
            errors.rejectValue("password", "not-empty");
        }

        if (Objects.isNull(form.getId()) && Objects.nonNull(employeeService.findByEmail(form.getEmail()))) {
            errors.rejectValue("email", "already-exist");
        }

        if (!Objects.equals(form.getPassword(), form.getConfirmPassword())) {
            errors.rejectValue("confirmPassword", "not-matches");
        }

        if (Objects.isNull(form.getId()) && Objects.nonNull(employeeService.findByPhone(form.getPhone()))) {
            errors.rejectValue("phone", "already-exist");
        }
    }

}
