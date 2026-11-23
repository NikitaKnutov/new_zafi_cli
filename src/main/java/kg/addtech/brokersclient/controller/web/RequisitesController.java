package kg.addtech.brokersclient.controller.web;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.form.CollectionForm;
import kg.addtech.brokersclient.form.DistillationForm;
import kg.addtech.brokersclient.form.requisites.BankRequisitesForm;
import kg.addtech.brokersclient.form.requisites.CryptoRequisitesForm;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.requisites.BankRequisitesService;
import kg.addtech.brokersclient.service.requisites.CryptoRequisitesService;
import kg.addtech.brokersclient.table.requisites.BankRequisitesTableBuilder;
import kg.addtech.brokersclient.table.requisites.CryptoRequisitesTableBuilder;
import kg.addtech.brokersclient.util.RedirectUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;


@Controller
@RequiredArgsConstructor
@RequestMapping("/requisites")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class RequisitesController {

    BankRequisitesService bankRequisitesService;
    CryptoRequisitesService cryptoRequisitesService;
    HistoryService historyService;
    EmployeeService employeeService;
    BankRequisitesTableBuilder bankRequisitesTable;
    CryptoRequisitesTableBuilder cryptoRequisitesTable;

    @GetMapping("/bank")
    public ModelAndView bank(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView("/requisites/bank")
                .addObject("table", bankRequisitesTable.getTable(employee))
                .addObject("banks", new CollectionForm<>(bankRequisitesService.getByUser(employee)))
                .addObject("bankAccounts", historyService.getBrokerBankAccount(employee));
    }

    @GetMapping("/bank/details/{bankRequisites}")
    public ModelAndView bankDatils(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam CommonReference currency,
            @PathVariable("bankRequisites") BankRequisites bankRequisites
    ) {
        return new ModelAndView("/requisites/bank-details")
                .addObject("currency", currency)
                .addObject("bankRequisites", bankRequisites)
                .addObject("bankAccounts", historyService.getBankDetails(currency, bankRequisites));
    }

    @GetMapping("/crypto/details/{cryptoRequisites}")
    public ModelAndView cryptoDatils(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam CommonReference currency,
            @PathVariable("cryptoRequisites") CryptoRequisites cryptoRequisites
    ) {
        return new ModelAndView("/requisites/crypto-details")
                .addObject("currency", currency)
                .addObject("cryptoRequisites", cryptoRequisites)
                .addObject("cryptoAccounts", historyService.getCryptoDetails(currency, cryptoRequisites));
    }

    @GetMapping("/crypto")
    public ModelAndView crypto(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView("/requisites/crypto")
                .addObject("table", cryptoRequisitesTable.getTable(employee))
                .addObject("banks", new CollectionForm<>(cryptoRequisitesService.getByUser(employee)))
                .addObject("bankAccounts", historyService.getBrokerPurseAccount(employee));
    }


    @PostMapping("/bank/create")
    public ModelAndView bank(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @ModelAttribute BankRequisitesForm form
    ) {
        Employee employee = employeeService.findById(principal.getId());
        bankRequisitesService.create(form, employee);
        return RedirectUtil.redirect("/requisites/bank");
    }

    @PostMapping("/crypto/create")
    public ModelAndView crypto(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @ModelAttribute CryptoRequisitesForm form
    ) {
        Employee employee = employeeService.findById(principal.getId());
        cryptoRequisitesService.create(form, employee);
        return RedirectUtil.redirect("/requisites/crypto");
    }

    @GetMapping("/bank/create")
    public ModelAndView bankCreate(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        return new ModelAndView("/requisites/bankCreate")
                .addObject("domain", new BankRequisitesForm());
    }

    @GetMapping("/crypto/create")
    public ModelAndView cryptoCreate(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        return new ModelAndView("/requisites/cryptoCreate")
                .addObject("domain", new CryptoRequisitesForm());
    }

    @PostMapping("/bank/edit")
    public ModelAndView bankEdit(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") BankRequisites requisites,
            @ModelAttribute BankRequisitesForm form
    ) {
        Employee employee = employeeService.findById(principal.getId());
        bankRequisitesService.edit(requisites, form, employee);
        return RedirectUtil.redirect("/requisites/bank");
    }

    @PostMapping("/crypto/edit")
    public ModelAndView cryptoEdit(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") CryptoRequisites requisites,
            @ModelAttribute CryptoRequisitesForm form
    ) {
        Employee employee = employeeService.findById(principal.getId());
        cryptoRequisitesService.edit(requisites, form, employee);
        return RedirectUtil.redirect("/requisites/crypto");
    }

    @GetMapping("/bank/edit")
    public ModelAndView bankEdit(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") BankRequisites requisites
    ) {
        return new ModelAndView("/requisites/bankEdit")
                .addObject("domain", new BankRequisitesForm(requisites));
    }

    @GetMapping("/crypto/edit")
    public ModelAndView cryptoEdit(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") CryptoRequisites requisites
    ) {
        return new ModelAndView("/requisites/cryptoEdit")
                .addObject("domain", new CryptoRequisitesForm(requisites));
    }

    @GetMapping("/bank/view")
    public ModelAndView bankView(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") BankRequisites requisites
    ) {
        return new ModelAndView("/requisites/bankView")
                .addObject("domain", new BankRequisitesForm(requisites));
    }

    @GetMapping("/crypto/view")
    public ModelAndView cryptoView(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam("id") CryptoRequisites requisites
    ) {
        return new ModelAndView("/requisites/cryptoView")
                .addObject("domain", new CryptoRequisitesForm(requisites));
    }

    @GetMapping("/bank/distillation/{bankRequisites}")
    public ModelAndView distillationBank(
            @PathVariable("bankRequisites") BankRequisites bankRequisites,
            @RequestParam CommonReference currency,
            @RequestParam("client") Employee client

    ) {
        return new ModelAndView("/requisites/distillation-bank")
                .addObject("domain", new DistillationForm(bankRequisites, client, currency));
    }

    @PostMapping("/bank/distillation/{bankRequisites}")
    public ModelAndView distillationBank(
            @ModelAttribute("domain") DistillationForm form
    ) {
        historyService.distillationBank(form);
        return RedirectUtil.redirect("/requisites/bank");
    }

    @GetMapping("/crypto/distillation/{cryptoRequisites}")
    public ModelAndView distillationCrypto(
            @PathVariable("cryptoRequisites") CryptoRequisites cryptoRequisites,
            @RequestParam CommonReference currency,
            @RequestParam("client") Employee client
    ) {
        return new ModelAndView("/requisites/distillation-crypto")
                .addObject("domain", new DistillationForm(cryptoRequisites, client, currency));
    }

    @PostMapping("/crypto/distillation/{cryptoRequisites}")
    public ModelAndView distillationCrypto(
            @ModelAttribute("domain") DistillationForm form
    ) {
        historyService.distillationBank(form);
        return RedirectUtil.redirect("/requisites/crypto");
    }
}
