package kg.addtech.brokersclient.controller.web.reference;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.form.reference.CommonReferenceForm;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import kg.addtech.brokersclient.table.reference.CommonReferenceTable;
import kg.addtech.brokersclient.util.RedirectUtil;
import kg.addtech.brokersclient.validator.CommonReferenceFormValidator;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Controller
@AllArgsConstructor
@RequestMapping("/common-reference")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CommonReferenceController {

    CommonReferenceTable table;
    CommonReferenceService commonReferenceService;
    CommonReferenceFormValidator validator;

    @InitBinder("domain")
    public void formValidator(WebDataBinder webDataBinder) {
        if (webDataBinder.getTarget() instanceof CommonReferenceForm) {
            webDataBinder.addValidators(validator);
        }
    }


    @GetMapping("/create")
    public ModelAndView create() {
        return new ModelAndView(String.format("%s/create", templates()))
                .addObject("domain", new CommonReferenceForm());
    }

    @PostMapping("/create")
    public ModelAndView create(
            @Valid @ModelAttribute("domain") CommonReferenceForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        if (bindingResult.hasErrors())
            return new ModelAndView(String.format("%s/create", templates()))
                    .addObject("domain", form);
        commonReferenceService.create(form);
        return RedirectUtil.redirect(url());
    }

    @GetMapping("/edit")
    public ModelAndView edit(
            @RequestParam("id") CommonReference commonReference
    ) {
        return new ModelAndView(String.format("%s/edit", templates()))
                .addObject("domain", new CommonReferenceForm(commonReference));
    }

    @PostMapping("/edit")
    public ModelAndView edit(
            @RequestParam("id") CommonReference commonReference,
            @Valid @ModelAttribute("domain") CommonReferenceForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        if (bindingResult.hasErrors())
            return new ModelAndView(String.format("%s/edit", templates()))
                    .addObject("domain", form);
        commonReferenceService.edit(commonReference, form);
        return RedirectUtil.redirect(url());
    }

    @GetMapping
    public ModelAndView list() {
        return new ModelAndView(String.format("%s/list", templates()))
                .addObject("table", table);
    }

    public @NotNull String templates() {
        return "/common-reference";
    }

    public @NotNull String url() {
        return "/common-reference";
    }


}
