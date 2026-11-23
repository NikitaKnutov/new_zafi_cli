package kg.addtech.brokersclient.validator;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.enumerated.ConversionType;
import kg.addtech.brokersclient.form.ConversionForm;
import kg.addtech.brokersclient.repository.HistoryRepository;
import kg.addtech.brokersclient.util.MoneyValue;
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
public class ConversionFormValidator implements Validator {

    private static final Long FIAT_REFERENCE_TYPE = 2L;
    private static final Long CRYPTO_REFERENCE_TYPE = 4L;

    HistoryRepository historyRepository;


    @Override
    public boolean supports(Class<?> aClass) {
        return ConversionForm.class.isAssignableFrom(aClass);
    }

    @Override
    public void validate(Object o, Errors errors) {
        if (!(o instanceof ConversionForm)) {
            return;
        }

        final ConversionForm form = (ConversionForm) o;
        BigDecimal currentSum = validateCurrentSum(form, errors);
        validateExchangeRate(form, errors);
        validateCurrencyShape(form, errors);
        validateCommissionSource(form, errors);
        validateAvailableBalance(form, currentSum, errors);
    }

    private BigDecimal validateCurrentSum(ConversionForm form, Errors errors) {
        BigDecimal currentSum = parseMoney("currentSum", form.getCurrentSum(), "incorrect-amount", errors);
        if (currentSum == null || currentSum.compareTo(BigDecimal.ZERO) <= 0) {
            rejectOnce(errors, "currentSum", "incorrect-amount");
        }
        return currentSum;
    }

    private void validateExchangeRate(ConversionForm form, Errors errors) {
        if (Boolean.TRUE.equals(form.getMarketRate()) && !Boolean.TRUE.equals(form.getExchangeRateRequired())) {
            return;
        }
        BigDecimal exchangeRate = parseMoney("exchangeRate", form.getExchangeRate(), "incorrect-amount", errors);
        if (exchangeRate == null || exchangeRate.compareTo(BigDecimal.ZERO) <= 0) {
            rejectOnce(errors, "exchangeRate", "incorrect-amount");
        }
    }

    private void validateCurrencyShape(ConversionForm form, Errors errors) {
        if (Boolean.TRUE.equals(form.getCurrentIsCrypto()) && Boolean.TRUE.equals(form.getTargetIsCrypto())) {
            rejectOnce(errors, "targetCurrency", "incorrect-currency");
        }
        validateCurrencyType("currentCurrency", form.getCurrentCurrency(), form.getCurrentIsCrypto(), errors);
        validateCurrencyType("targetCurrency", form.getTargetCurrency(), form.getTargetIsCrypto(), errors);
    }

    private void validateCurrencyType(String field, CommonReference currency, Boolean isCrypto, Errors errors) {
        if (currency == null || isCrypto == null) {
            return;
        }
        Long expectedType = Boolean.TRUE.equals(isCrypto) ? CRYPTO_REFERENCE_TYPE : FIAT_REFERENCE_TYPE;
        if (!hasReferenceType(currency, expectedType)) {
            rejectOnce(errors, field, "incorrect-currency");
        }
    }

    private void validateCommissionSource(ConversionForm form, Errors errors) {
        if (!Boolean.FALSE.equals(form.getCurrentIsCrypto()) || !Boolean.FALSE.equals(form.getTargetIsCrypto())) {
            return;
        }
        if (!ConversionType.CURRENT.name().equals(form.getCommissionSource())
                && !ConversionType.TARGET.name().equals(form.getCommissionSource())) {
            rejectOnce(errors, "commissionSource", "incorrect-value");
        }
    }

    private void validateAvailableBalance(ConversionForm form, BigDecimal currentSum, Errors errors) {
        if (currentSum == null) {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication != null ? authentication.getPrincipal() : null;
        BigDecimal sum = null;
        if (hasRole(principal, "ROLE_ADMIN")) {
            if (hasId(form.getCurrentCurrency()) && Objects.nonNull(form.getCurrentBankRequisites())) {
                sum = historyRepository.getBankAvailableSum(
                        form.getCurrentCurrency().getId(),
                        form.getCurrentBankRequisites().getId());
            }
            if (hasId(form.getCurrentCurrency()) && Objects.nonNull(form.getCurrentCryptoRequisites())) {
                sum = historyRepository.getCryptoAvailableSum(
                        form.getCurrentCurrency().getId(),
                        form.getCurrentCryptoRequisites().getId());
            }
        } else {
            Long currentUserId = currentUserId(principal);
            if (currentUserId != null && hasId(form.getCurrentCurrency()) && Boolean.FALSE.equals(form.getCurrentIsCrypto())) {
                sum = historyRepository.getClientBankAvailableSum(currentUserId, form.getCurrentCurrency().getId());
            } else if (currentUserId != null && hasId(form.getCurrentCurrency()) && Boolean.TRUE.equals(form.getCurrentIsCrypto())) {
                sum = historyRepository.getClientCryptoAvailableSum(currentUserId, form.getCurrentCurrency().getId());
            }
        }

        if (Objects.isNull(sum) || currentSum.compareTo(sum) > 0) {
            rejectOnce(errors, "currentSum", "incorrect-amount");
        }
    }

    private BigDecimal parseMoney(String field, String value, String errorCode, Errors errors) {
        try {
            return MoneyValue.parse(value);
        } catch (RuntimeException e) {
            rejectOnce(errors, field, errorCode);
            return null;
        }
    }

    private boolean hasReferenceType(CommonReference reference, Long typeId) {
        return reference != null
                && reference.getType() != null
                && Objects.equals(reference.getType().getId(), typeId);
    }

    private boolean hasId(CommonReference reference) {
        return reference != null && reference.getId() != null;
    }

    private boolean hasRole(Object principal, String role) {
        if (principal instanceof Employee) {
            return ((Employee) principal).hasRole(role);
        }
        if (principal instanceof EmployeePrincipalDto) {
            return ((EmployeePrincipalDto) principal).hasRole(role);
        }
        return false;
    }

    private Long currentUserId(Object principal) {
        if (principal instanceof Employee) {
            return ((Employee) principal).getId();
        }
        if (principal instanceof EmployeePrincipalDto) {
            return ((EmployeePrincipalDto) principal).getId();
        }
        return null;
    }

    private void rejectOnce(Errors errors, String field, String errorCode) {
        if (!errors.hasFieldErrors(field)) {
            errors.rejectValue(field, errorCode);
        }
    }
}
