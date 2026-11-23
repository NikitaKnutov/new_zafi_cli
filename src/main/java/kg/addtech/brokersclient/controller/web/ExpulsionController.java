package kg.addtech.brokersclient.controller.web;

import kg.addtech.brokersclient.controller.web.crud.CrudController;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.form.BankAccountForm;
import kg.addtech.brokersclient.form.CollectionForm;
import kg.addtech.brokersclient.form.ExpulsionFilter;
import kg.addtech.brokersclient.form.requisites.HistoryForm;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.report.ExpulsionExcelReportWriter;
import kg.addtech.brokersclient.service.report.ExpulsionPdfReportWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;
import java.beans.PropertyEditorSupport;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


@Controller
@RequiredArgsConstructor
@RequestMapping("/expulsion")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class ExpulsionController implements CrudController {

    private static final DateTimeFormatter HISTORY_EXPORT_DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    HistoryService historyService;
    EmployeeService employeeService;
    ExpulsionExcelReportWriter excelReportWriter;
    ExpulsionPdfReportWriter pdfReportWriter;
    Logger log = LoggerFactory.getLogger(ExpulsionController.class);

    @InitBinder("domain")
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Employee.class, "employee", new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.isBlank()) {
                    setValue(null);
                    return;
                }
                setValue(employeeService.findById(Long.valueOf(text)));
            }
        });
    }

    @GetMapping
    public ModelAndView get(@AuthenticationPrincipal EmployeePrincipalDto principal,
                            @ModelAttribute("domain") ExpulsionFilter filter) {
        log.info("GET /expulsion called for employee: {}", principal != null ? principal.getId() : "null");

        if (principal == null) {
            log.warn("Employee is null in GET /expulsion");
            return new ModelAndView("error/500");
        }

        try {
            return buildModelAndView(principal, filter);
        } catch (Exception e) {
            log.error("Error in GET /expulsion: ", e);
            return new ModelAndView("error/500");
        }
    }


    @PostMapping
    public ModelAndView post(@AuthenticationPrincipal EmployeePrincipalDto principal,
                             @ModelAttribute("domain") ExpulsionFilter filter) {
        if (principal == null) {
            log.warn("Employee is null in POST /expulsion");
            return new ModelAndView("error/500");
        }

        try {
            return buildModelAndView(principal, filter);
        } catch (Exception e) {
            log.error("Error in POST /expulsion", e);
            return new ModelAndView("error/500");
        }
    }

    @Override
    public String templates() {
        return "/expulsion";
    }

    @Override
    public String url() {
        return "/expulsion";
    }

    @GetMapping("/export")
    public void export(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @RequestParam(value = "format", defaultValue = "excel") String format,
            @RequestParam(value = "dateFrom", required = false) String dateFrom,
            @RequestParam(value = "dateTo", required = false) String dateTo,
            @RequestParam(value = "employee", required = false) Long employeeId,
            HttpServletResponse response
    ) throws IOException {

        if (principal == null) {
            log.warn("Employee is null in GET /expulsion/export");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        Employee employee = employeeService.findById(principal.getId());
        ExpulsionFilter filter = new ExpulsionFilter();
        filter.setDateFrom(parseDate(dateFrom));
        filter.setDateTo(parseDate(dateTo));
        if (employeeId != null) {
            filter.setEmployee(employeeService.findById(employeeId));
        }

        List<HistoryForm> history = Objects.requireNonNullElse(
                historyService.get(employee, filter),
                Collections.emptyList()
        );

        if ("excel".equalsIgnoreCase(format)) {
            ReportContext reportContext = buildReportContext(employee, filter);
            exportToExcel(
                    history,
                    reportContext.reportClient,
                    reportContext.bankAccounts,
                    reportContext.purseAccounts,
                    response
            );
        } else if ("pdf".equalsIgnoreCase(format)) {
            ReportContext reportContext = buildReportContext(employee, filter);
            exportToPdf(
                    history,
                    reportContext.reportClient,
                    reportContext.bankAccounts,
                    reportContext.purseAccounts,
                    response
            );
        }
    }

    private ReportContext buildReportContext(Employee employee, ExpulsionFilter filter) {
        boolean isAdmin = employee.hasRole("ROLE_ADMIN");
        boolean adminWithoutSelectedClient = isAdmin && filter.getEmployee() == null;
        Employee reportClient = isAdmin && filter.getEmployee() != null ? filter.getEmployee() : employee;
        if (adminWithoutSelectedClient) {
            reportClient = null;
        }

        CollectionForm<BankAccountForm> bankAccounts = adminWithoutSelectedClient
                ? new CollectionForm<>(Collections.emptyList())
                : historyService.getClientBankAccount(reportClient);
        CollectionForm<BankAccountForm> purseAccounts = adminWithoutSelectedClient
                ? new CollectionForm<>(Collections.emptyList())
                : historyService.getClientPurseAccount(reportClient);

        return new ReportContext(reportClient, bankAccounts, purseAccounts);
    }

    private ModelAndView buildModelAndView(EmployeePrincipalDto principal, ExpulsionFilter filter) {
        Employee employee = employeeService.findById(principal.getId());
        ExpulsionFilter effectiveFilter = filter != null ? filter : new ExpulsionFilter();
        List<HistoryForm> history = Objects.requireNonNullElse(
                historyService.get(employee, effectiveFilter),
                Collections.emptyList()
        );

        boolean isAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        ModelAndView modelAndView = new ModelAndView(String.format("/expulsion/%s", "index"))
                .addObject("domain", effectiveFilter)
                .addObject("history", history)
                .addObject("user", employee)
                .addObject("bankAccounts", new CollectionForm<>(Collections.emptyList()))
                .addObject("purseAccounts", new CollectionForm<>(Collections.emptyList()));

        if (isAdmin && effectiveFilter.getEmployee() != null) {
            modelAndView
                    .addObject("bankAccounts", historyService.getClientBankAccount(effectiveFilter.getEmployee()))
                    .addObject("purseAccounts", historyService.getClientPurseAccount(effectiveFilter.getEmployee()));
        } else if (!isAdmin) {
            modelAndView
                    .addObject("bankAccounts", historyService.getClientBankAccount(employee))
                    .addObject("purseAccounts", historyService.getClientPurseAccount(employee));
        }

        return modelAndView;
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value, HISTORY_EXPORT_DATE_FORMAT);
    }

    private void exportToExcel(List<HistoryForm> history,
                               Employee reportClient,
                               CollectionForm<BankAccountForm> bankAccounts,
                               CollectionForm<BankAccountForm> purseAccounts,
                               HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment()
                        .filename(historyExportFilename("xlsx"), StandardCharsets.UTF_8)
                        .build()
                        .toString()
        );

        excelReportWriter.write(response.getOutputStream(), reportClient, history, bankAccounts, purseAccounts);
    }

    private void exportToPdf(List<HistoryForm> history,
                             Employee reportClient,
                             CollectionForm<BankAccountForm> bankAccounts,
                             CollectionForm<BankAccountForm> purseAccounts,
                             HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.inline()
                        .filename(historyExportFilename("pdf"), StandardCharsets.UTF_8)
                        .build()
                        .toString()
        );

        try {
            pdfReportWriter.write(response.getOutputStream(), reportClient, history, bankAccounts, purseAccounts);
        } catch (Exception e) {
            log.error("Error generating PDF export", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private String historyExportFilename(String extension) {
        return "история_операций_" + LocalDate.now().format(HISTORY_EXPORT_DATE_FORMAT) + "." + extension;
    }

    private static class ReportContext {
        private final Employee reportClient;
        private final CollectionForm<BankAccountForm> bankAccounts;
        private final CollectionForm<BankAccountForm> purseAccounts;

        private ReportContext(Employee reportClient,
                              CollectionForm<BankAccountForm> bankAccounts,
                              CollectionForm<BankAccountForm> purseAccounts) {
            this.reportClient = reportClient;
            this.bankAccounts = bankAccounts;
            this.purseAccounts = purseAccounts;
        }
    }
}
