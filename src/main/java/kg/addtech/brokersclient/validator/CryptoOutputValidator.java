package kg.addtech.brokersclient.validator;


import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.form.inputoutput.CryptoOutputForm;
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
public class CryptoOutputValidator implements Validator {

    HistoryRepository historyRepository;


    @Override
    public boolean supports(Class<?> aClass) {
        return CryptoOutputForm.class.isAssignableFrom(aClass);
    }

    @Override
    public void validate(Object o, Errors errors) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Employee currentUser = (Employee) authentication.getPrincipal();

        if (o instanceof CryptoOutputForm) {
            final CryptoOutputForm form = (CryptoOutputForm) o;
            BigDecimal sum = historyRepository.getClientCryptoAvailableSum(currentUser.getId(), form.getCurrency().getId());
            BigDecimal formSum = form.getSumAmount();
            if (Objects.isNull(sum) || Objects.isNull(formSum) || formSum.compareTo(sum) > 0) {
                errors.rejectValue("sum", "incorrect-amount");
            }
        }

    }
}
