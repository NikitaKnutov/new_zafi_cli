package kg.addtech.brokersclient.controller.web.inputoutput;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.form.inputoutput.CryptoInputForm;
import kg.addtech.brokersclient.form.inputoutput.EditCryptoInputForm;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.inputoutput.CryptoInputService;
import kg.addtech.brokersclient.table.inputoutput.CryptoInputTableBuilder;
import kg.addtech.brokersclient.util.RedirectUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import jakarta.validation.constraints.NotNull;

@Controller
@RequiredArgsConstructor
@RequestMapping("/crypto/input")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CryptoInputController {

    CryptoInputService service;
    CryptoInputTableBuilder table;
    HistoryService historyService;
    EmployeeService employeeService;

    @GetMapping()
    public ModelAndView list(
            @AuthenticationPrincipal EmployeePrincipalDto principal) {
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
                .addObject("domain", new CryptoInputForm()
                        .setBill(employee.getPersonalAccountNumber())
                        .setContractNumber(employee.getContractNumber())
                );
    }

    @PostMapping("/create")
    public ModelAndView create(
            @ModelAttribute CryptoInputForm form,
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        Employee employee = employeeService.findById(principal.getId());
        service.create(form, employee);
        return RedirectUtil.redirect(url());
    }

    @GetMapping("/confirm")
    public ModelAndView confirm(@RequestParam("id") Input entity) {
        return new ModelAndView(String.format("%s/edit", templates()))
                .addObject("domain", new EditCryptoInputForm(entity));
    }

    @GetMapping("/view")
    public ModelAndView view(@RequestParam("id") Input entity) {
        return new ModelAndView(String.format("%s/view", templates()))
                .addObject("domain", new EditCryptoInputForm(entity));
    }

    @PostMapping("/confirm")
    public ModelAndView confirm(
            @ModelAttribute("domain") EditCryptoInputForm form,
            @RequestParam("id") Input entity
    ) {
        service.edit(form, entity);
        return RedirectUtil.redirect(url());
    }

    @PostMapping("/execute")
    public ModelAndView execute(
            @ModelAttribute("domain") EditCryptoInputForm form,
            @RequestParam("id") Input entity
    ) {
        Input saved = service.edit(form, entity);
        service.execute(saved);
        return RedirectUtil.redirect(String.format("%s/executed", url()));
    }

    @GetMapping("/cancel")
    public ModelAndView cancel(
            @RequestParam("id") Input entity
    ) {
        service.cancel(entity);
        return RedirectUtil.redirect(String.format("%s/confirmed", url()));
    }

    @GetMapping("/confirm-by-client")
    public ModelAndView confirmByClient(
            @RequestParam("id") Input entity
    ) {
        service.confirmByClient(entity);
        return RedirectUtil.redirect(String.format("%s/confirmed", url()));
    }

    @GetMapping("/cancel-by-client")
    public ModelAndView cancelByClient(
            @RequestParam("id") Input entity
    ) {
        service.cancelByClient(entity);
        return RedirectUtil.redirect(String.format("%s/confirmed", url()));
    }

    @GetMapping("/execute")
    public ModelAndView execute(
            @RequestParam("id") Input entity
    ) {
        service.execute(entity);
        return RedirectUtil.redirect(String.format("%s/executed", url()));
    }

    public @NotNull String templates() {
        return "/crypto/input";
    }

    public @NotNull String url() {
        return "/crypto/input";
    }

}
