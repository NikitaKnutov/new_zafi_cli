package kg.addtech.brokersclient.controller.web;

import kg.addtech.brokersclient.controller.web.crud.AbstractCrudController;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.form.employee.ChangePasswordForm;
import kg.addtech.brokersclient.form.employee.EmployeeForm;
import kg.addtech.brokersclient.service.crud.FormCrudService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.table.employee.EmployeeTable;
import kg.addtech.brokersclient.util.RedirectUtil;
import kg.addtech.brokersclient.validator.EmployeeFormValidator;
import kg.addtech.brokersclient.validator.PasswordFormValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Secured("ROLE_ADMIN")
@Controller
@RequestMapping("/employee")
public class EmployeeController extends AbstractCrudController<EmployeeForm, Employee> {
    private final static Logger LOGGER = LoggerFactory.getLogger(EmployeeController.class);

    private final EmployeeFormValidator employeeFormValidator;
    private final EmployeeTable employeeTable;
    private final EmployeeService employeeService;
    private final PasswordFormValidator passwordFormValidator;

    public EmployeeController(
            @NotNull FormCrudService<EmployeeForm, Employee> service,
            EmployeeFormValidator employeeFormValidator,
            EmployeeTable employeeTable,
            EmployeeService employeeService,
            PasswordFormValidator passwordFormValidator
    ) {
        super(service);
        this.employeeFormValidator = employeeFormValidator;
        this.employeeTable = employeeTable;
        this.employeeService = employeeService;
        this.passwordFormValidator = passwordFormValidator;
    }

    @InitBinder("domain")
    public void formValidator(WebDataBinder webDataBinder) {
        if (webDataBinder.getTarget() instanceof EmployeeForm) {
            webDataBinder.addValidators(employeeFormValidator);
        } else if (webDataBinder.getTarget() instanceof ChangePasswordForm) {
            webDataBinder.addValidators(passwordFormValidator);
        }
    }

    @GetMapping
    public ModelAndView li() {
        return new ModelAndView(String.format("%s/list", templates()))
                .addObject("table", employeeTable.build());
    }

    @GetMapping("/create")
    public ModelAndView create() {
        return new ModelAndView(String.format("%s/create", templates()))
                .addObject("domain", new EmployeeForm());
    }

    @PostMapping("/create")
    public ModelAndView create(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @Valid @ModelAttribute("domain") EmployeeForm form,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors())
            return new ModelAndView(String.format("%s/create", templates()))
                    .addObject("domain", form);
        employeeService.create(form);
        return RedirectUtil.redirect(url());
    }

    @GetMapping("/edit")
    public ModelAndView edit(
            @RequestParam("id") Employee entity
    ) {
        return new ModelAndView(String.format("%s/edit", templates()))
                .addObject("domain", new EmployeeForm(entity));
    }

    @PostMapping("/edit")
    public ModelAndView edit(
            @RequestParam("id") Employee entity,
            @Valid @ModelAttribute("domain") EmployeeForm form,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors())
            return new ModelAndView(String.format("%s/edit", templates()))
                    .addObject("domain", form);
        employeeService.update(form, entity);
        return RedirectUtil.redirect(url());
    }

    @GetMapping("/change-password")
    public ModelAndView changePassword(
            @RequestParam("id") Employee employee
    ) {
        LOGGER.debug("Change password for: {}", employee.getUsername());
        ChangePasswordForm form = new ChangePasswordForm();
        form.setId(employee.getId());
        return new ModelAndView("employee/change-password")
                .addObject("domain", form);
    }

    @PostMapping("/change-password")
    public ModelAndView changePassword(
            @RequestParam("id") Employee employee,
            @Valid @ModelAttribute("domain") ChangePasswordForm form,
            BindingResult bindingResult
    ) {
        LOGGER.debug("Form: {}", form.toString());
        if (bindingResult.hasErrors()) {
            return new ModelAndView("employee/change-password")
                    .addObject("domain", form);
        }
        employeeService.changePassword(form, employee);
        LOGGER.debug("Change password - success!");
        return RedirectUtil.redirect("/employee");
    }

    @GetMapping("/deactivate")
    public ModelAndView deactivate(
            @RequestParam("id") Employee employee
    ) {
        employeeService.deactivate(employee);
        return RedirectUtil.redirect(url());
    }

    @GetMapping("/activate")
    public ModelAndView activate(
            @RequestParam("id") Employee employee
    ) {
        employeeService.activate(employee);
        return RedirectUtil.redirect(url());
    }

    @Override
    public @NotNull String templates() {
        return "/employee";
    }

    @Override
    public @NotNull String url() {
        return "/employee";
    }

}
