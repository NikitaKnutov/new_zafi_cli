package kg.addtech.brokersclient.validator;


import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.form.inputoutput.OutputForm;
import kg.addtech.brokersclient.repository.HistoryRepository;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import java.math.BigDecimal;
import java.util.Objects;

@Component
@AllArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class OutputValidator implements Validator {

    HistoryRepository historyRepository;


    @Override
    public boolean supports(Class<?> aClass) {
        return OutputForm.class.isAssignableFrom(aClass);
    }

    @Override
    public void validate(Object o, Errors errors) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Employee currentUser = (Employee) authentication.getPrincipal();

        if (o instanceof OutputForm) {
            final OutputForm form = (OutputForm) o;
            BigDecimal sum = historyRepository.getClientBankAvailableSum(currentUser.getId(), form.getCurrency().getId());
            BigDecimal formSum = form.getSumAmount();
            if (Objects.isNull(sum) || Objects.isNull(formSum) || formSum.compareTo(sum) > 0) {
                errors.rejectValue("sum", "incorrect-amount");
            }
        }
    }
}
