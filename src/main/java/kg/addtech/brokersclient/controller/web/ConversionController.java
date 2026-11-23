package kg.addtech.brokersclient.controller.web;

import kg.addtech.brokersclient.controller.web.crud.CrudController;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.form.ConversionForm;
import kg.addtech.brokersclient.service.ConversionsService;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.table.conversion.ConversionTableBuilder;
import kg.addtech.brokersclient.util.RedirectUtil;
import kg.addtech.brokersclient.validator.ConversionFormValidator;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import jakarta.validation.Valid;


@Controller
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequestMapping("/conversion")
public class ConversionController implements CrudController {

    ConversionsService service;
    HistoryService historyService;
    ConversionTableBuilder tableBuilder;
    ConversionFormValidator conversionFormValidator;
    EmployeeService employeeService;

    @InitBinder("domain")
    public void formValidator(WebDataBinder webDataBinder) {
        if (webDataBinder.getTarget() instanceof ConversionForm) {
            webDataBinder.addValidators(conversionFormValidator);
        }
    }

    @GetMapping("/{status}")
    public ModelAndView list(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @PathVariable String status
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView(String.join("/", templates(), "requests"))
                .addObject("table", tableBuilder.getTable(employee, status));
    }


    @GetMapping()
    public ModelAndView get(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {

        return new ModelAndView(String.join("/", templates(), "conversion"))
                .addObject("domain", new ConversionForm())
                .addObject("type", "bank");

    }


    @PostMapping()
    public ModelAndView exchange(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @ModelAttribute("domain") @Valid ConversionForm conversionForm,
            BindingResult bindingResult

    ) {
        if (bindingResult.hasErrors())
            return new ModelAndView(String.join("/", templates(), "conversion"))
                    .addObject("domain", conversionForm)
                    .addObject("type", "bank");

        Employee employee = employeeService.findById(principal.getId());
        service.exchange(conversionForm, employee);
        return RedirectUtil.redirect(String.join("/", url(), "executed"));
    }


    @GetMapping("/client")
    public ModelAndView getClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView(String.join("/", templates(), "conversionClient"))
                .addObject("bankAccounts", historyService.getClientBankAccount(employee))
                .addObject("purseAccounts", historyService.getClientPurseAccount(employee))
                .addObject("domain", new ConversionForm());
    }

    @PostMapping("/client")
    public ModelAndView exchangeClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @ModelAttribute("domain") @Valid ConversionForm conversionForm,
            BindingResult bindingResult,
            @RequestParam(value = "confirmed", defaultValue = "false") boolean confirmed
    ) {
        Employee employee = employeeService.findById(principal.getId());
        if (bindingResult.hasErrors() || !confirmed) {
            return new ModelAndView(String.join("/", templates(), "conversionClient"))
                    .addObject("bankAccounts", historyService.getClientBankAccount(employee))
                    .addObject("purseAccounts", historyService.getClientPurseAccount(employee))
                    .addObject("domain", conversionForm);
        }
        service.exchangeClient(conversionForm, employee);
        return RedirectUtil.redirect(String.join("/", url(), "new"));
    }

    @GetMapping("/execute")
    public ModelAndView edit(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") Long id
    ) {
        Conversion conversion = service.findAdminAccessibleById(id, principal);

        return new ModelAndView(String.join("/", templates(), "edit"))
                .addObject("domain", new ConversionForm(conversion));
    }

    @PostMapping("/execute")
    public ModelAndView edit(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") Long id,
            @ModelAttribute("domain") @Valid ConversionForm form,
            BindingResult bindingResult
    ) {
        Conversion conversion = service.findAdminAccessibleById(id, principal);
        form.setExchangeRateRequired(true);
        conversionFormValidator.validate(form, bindingResult);
        if (bindingResult.hasErrors()) {
            return new ModelAndView(String.join("/", templates(), "edit"))
                    .addObject("domain", form);
        }
        service.execute(conversion, form);
        return RedirectUtil.redirect(String.join("/", url(), "executed"));
    }

    @GetMapping("/view")
    public ModelAndView view(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") Long id
    ) {
        Conversion conversion = service.findAccessibleById(id, principal);

        return new ModelAndView(String.join("/", templates(), "view"))
                .addObject("domain", new ConversionForm(conversion));
    }

    @GetMapping("/cancel")
    public ModelAndView cancel(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") Long id
    ) {
        Conversion conversion = service.findAdminAccessibleById(id, principal);
        service.cancel(conversion);
        return RedirectUtil.redirect(String.join("/", url(), "canceled"));
    }


    @Override
    public String templates() {
        return "/conversion";
    }

    @Override
    public String url() {
        return "/conversion";
    }
}
