package kg.addtech.brokersclient.validator;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.form.reference.CommonReferenceForm;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CommonReferenceFormValidator implements Validator {

    CommonReferenceService commonReferenceService;

    @Override
    public boolean supports(@NonNull Class<?> aClass) {
        return CommonReferenceForm.class.isAssignableFrom(aClass);
    }

    @Override
    public void validate(@NonNull Object o, @NonNull Errors errors) {
        CommonReferenceForm form = (CommonReferenceForm) o;
        CommonReference entity = commonReferenceService.findByTypeIdAndCode(form.getType().getId(), form.getCode());
        if (Objects.nonNull(entity) && !entity.getId().equals(form.getId())) {
            errors.rejectValue("code", "already-exist");
        }

    }
}
