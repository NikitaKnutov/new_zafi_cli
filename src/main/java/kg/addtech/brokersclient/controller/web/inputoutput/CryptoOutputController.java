package kg.addtech.brokersclient.controller.web.inputoutput;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.form.inputoutput.CryptoOutputForm;
import kg.addtech.brokersclient.form.inputoutput.EditCryptoOutputForm;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.inputoutput.CryptoOutputService;
import kg.addtech.brokersclient.table.inputoutput.CryptoOutputTableBuilder;
import kg.addtech.brokersclient.util.RedirectUtil;
import kg.addtech.brokersclient.validator.CryptoOutputValidator;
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
import jakarta.validation.constraints.NotNull;

@Controller
@RequiredArgsConstructor
@RequestMapping("/crypto/output")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CryptoOutputController {

    CryptoOutputService service;
    CryptoOutputTableBuilder table;
    CryptoOutputValidator cryptoOutputValidator;
    HistoryService historyService;
    EmployeeService employeeService;


    @InitBinder("domain")
    public void formValidator(WebDataBinder webDataBinder) {
        if (webDataBinder.getTarget() instanceof CryptoOutputForm) {
            webDataBinder.addValidators(cryptoOutputValidator);
        }
    }

    @GetMapping()
    public ModelAndView list(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView(String.format("%s/list", templates()))
                .addObject("table", table.getTable(employee, ""));
    }


    @GetMapping("/canceled")
    public ModelAndView canceled(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView(String.format("%s/list", templates()))
                .addObject("table", table.getTableCanceled(employee, ""));
    }

    @GetMapping("/confirmed")
    public ModelAndView confirmed(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView(String.format("%s/list", templates()))
                .addObject("table", table.getTableConformed(employee, ""));
    }

    @GetMapping("/canceled-by-client")
    public ModelAndView canceledByClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView(String.format("%s/list", templates()))
                .addObject("table", table.getTableCanceledByClient(employee, ""));
    }

    @GetMapping("/confirmed-by-client")
    public ModelAndView confirmedByClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView(String.format("%s/list", templates()))
                .addObject("table", table.getTableConformedByClient(employee, ""));
    }

    @GetMapping("/executed")
    public ModelAndView executed(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView(String.format("%s/list", templates()))
                .addObject("table", table.getTableExecuted(employee, ""));
    }

    @GetMapping("/create")
    public ModelAndView create(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView(String.format("%s/create", templates()))
                .addObject("purseAccount", historyService.getClientPurseAccount(employee))
                .addObject("domain", new CryptoOutputForm()
                        .setBill(employee.getPersonalAccountNumber())
                        .setContractNumber(employee.getContractNumber())
                );
    }

    @PostMapping("/create")
    public ModelAndView create(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @ModelAttribute("domain") @Valid CryptoOutputForm form,
            BindingResult bindingResult
    ) {
        Employee employee = employeeService.findById(principal.getId());
        if (bindingResult.hasErrors()) {
            return new ModelAndView(String.format("%s/create", templates()))
                    .addObject("purseAccount", historyService.getClientPurseAccount(employee))
                    .addObject("domain",
                            form
                                    .setBill(employee.getPersonalAccountNumber())
                                    .setContractNumber(employee.getContractNumber())
                    );
        }
        service.create(form, employee);
        return RedirectUtil.redirect(url());
    }

    @GetMapping("/confirm")
    public ModelAndView edit(@RequestParam("id") Output entity) {
        return new ModelAndView(String.format("%s/edit", templates()))
                .addObject("domain", new EditCryptoOutputForm(entity));
    }

    @GetMapping("/view")
    public ModelAndView view(@RequestParam("id") Output entity) {
        return new ModelAndView(String.format("%s/view", templates()))
                .addObject("domain", new EditCryptoOutputForm(entity));
    }

    @PostMapping("/confirm")
    public ModelAndView edit(
            @ModelAttribute("domain") EditCryptoOutputForm form,
            @RequestParam("id") Output entity
    ) {
        service.edit(form, entity);
        return RedirectUtil.redirect(url());
    }

    @GetMapping("/cancel")
    public ModelAndView cancel(
            @RequestParam("id") Output entity
    ) {
        service.cancel(entity);
        return RedirectUtil.redirect(String.format("%s/canceled", url()));
    }

    @GetMapping("/confirm-by-client")
    public ModelAndView confirmByClient(
            @RequestParam("id") Output entity
    ) {
        service.confirmByClient(entity);
        return RedirectUtil.redirect(String.format("%s/confirm-by-client", url()));
    }

    @GetMapping("/cancel-by-client")
    public ModelAndView cancelByClient(
            @RequestParam("id") Output entity
    ) {
        service.cancelByClient(entity);
        return RedirectUtil.redirect(String.format("%s/cancel-by-client", url()));
    }

    @GetMapping("/execute")
    public ModelAndView execute(
            @RequestParam("id") Output entity
    ) {
        service.execute(entity);
        return RedirectUtil.redirect(String.format("%s/executed", url()));
    }

    public @NotNull String templates() {
        return "/crypto/output";
    }

    public @NotNull String url() {
        return "/crypto/output";
    }

}
