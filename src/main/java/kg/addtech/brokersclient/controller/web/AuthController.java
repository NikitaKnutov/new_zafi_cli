package kg.addtech.brokersclient.controller.web;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.form.employee.EmployeeForm;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.util.RedirectUtil;
import kg.addtech.brokersclient.validator.EmployeeFormValidator;
import kg.addtech.brokersclient.validator.PasswordFormValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/auth")
public class AuthController {
    private final static Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    private final EmployeeService employeeService;
    private final PasswordFormValidator passwordFormValidator;
    private final EmployeeFormValidator employeeFormValidator;

    @Autowired
    public AuthController(
            EmployeeService employeeService,
            PasswordFormValidator passwordFormValidator,
            EmployeeFormValidator employeeFormValidator) {
        this.employeeService = employeeService;
        this.passwordFormValidator = passwordFormValidator;
        this.employeeFormValidator = employeeFormValidator;
    }

    @InitBinder("domain")
    public void updatePasswordValidator(WebDataBinder webDataBinder) {
        if (webDataBinder.getTarget() instanceof EmployeeForm) {
            webDataBinder.addValidators(employeeFormValidator);
        }
    }

    @GetMapping("/login")
    public ModelAndView login(
            @RequestParam(value = "error", required = false) Boolean error
    ) {
        return new ModelAndView("auth/login")
                .addObject("error", error);
    }


    @GetMapping("/registration")
    public ModelAndView create() {
        return new ModelAndView(String.format("%s/registration", "/auth"))
                .addObject("domain", new EmployeeForm());
    }

    @PostMapping("/registration")
    public ModelAndView create(
            @Valid @ModelAttribute("domain") EmployeeForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        if (bindingResult.hasErrors())
            return new ModelAndView(String.format("%s/registration", "/auth"))
                    .addObject("domain", form);
        employeeService.create(form);
        return RedirectUtil.redirect("/auth/login");
    }


}
