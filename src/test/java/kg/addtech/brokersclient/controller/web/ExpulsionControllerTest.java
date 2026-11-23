package kg.addtech.brokersclient.controller.web;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.form.BankAccountForm;
import kg.addtech.brokersclient.form.CollectionForm;
import kg.addtech.brokersclient.form.ExpulsionFilter;
import kg.addtech.brokersclient.form.requisites.HistoryForm;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.report.ExpulsionExcelReportWriter;
import kg.addtech.brokersclient.service.report.ExpulsionPdfReportWriter;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExpulsionControllerTest {

    private final HistoryService historyService = mock(HistoryService.class);
    private final EmployeeService employeeService = mock(EmployeeService.class);
    private final ExpulsionExcelReportWriter excelReportWriter = mock(ExpulsionExcelReportWriter.class);
    private final ExpulsionPdfReportWriter pdfReportWriter = mock(ExpulsionPdfReportWriter.class);
    private final ExpulsionController controller = new ExpulsionController(
            historyService,
            employeeService,
            excelReportWriter,
            pdfReportWriter
    );

    @Test
    void exportExcel_shouldEncodeNonAsciiDownloadFilename() throws Exception {
        EmployeePrincipalDto principal = principal(7L, false);
        Employee employee = employee(7L, "Client", false);
        when(employeeService.findById(7L)).thenReturn(employee);
        when(historyService.get(eq(employee), any(ExpulsionFilter.class))).thenReturn(Collections.emptyList());
        when(historyService.getClientBankAccount(employee)).thenReturn(new CollectionForm<>(Collections.emptyList()));
        when(historyService.getClientPurseAccount(employee)).thenReturn(new CollectionForm<>(Collections.emptyList()));

        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.export(principal, "excel", null, null, null, response);

        String contentDisposition = response.getHeader("Content-Disposition");
        assertThat(contentDisposition)
                .startsWith("attachment;")
                .contains("filename*=UTF-8''")
                .doesNotContain("история");
    }

    @Test
    void excelExportDelegatesToBrandedReportWriterWithSelectedAdminClient() throws Exception {
        Employee admin = employee(1L, "Admin", true);
        Employee client = employee(2L, "Client", false);
        HistoryForm row = new HistoryForm();
        row.setType("Вывод");
        CollectionForm<BankAccountForm> bankAccounts = new CollectionForm<>(Collections.emptyList());
        CollectionForm<BankAccountForm> purseAccounts = new CollectionForm<>(Collections.emptyList());

        when(employeeService.findById(1L)).thenReturn(admin);
        when(employeeService.findById(2L)).thenReturn(client);
        when(historyService.get(eq(admin), any(ExpulsionFilter.class))).thenReturn(List.of(row));
        when(historyService.getClientBankAccount(client)).thenReturn(bankAccounts);
        when(historyService.getClientPurseAccount(client)).thenReturn(purseAccounts);

        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.export(principal(1L, true), "excel", null, null, 2L, response);

        assertThat(response.getContentType()).isEqualTo("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(excelReportWriter).write(
                any(OutputStream.class),
                eq(client),
                eq(List.of(row)),
                eq(bankAccounts),
                eq(purseAccounts)
        );
    }

    @Test
    void excelExportUsesAuthenticatedClientWhenNonAdminSuppliesAnotherEmployeeId() throws Exception {
        Employee authenticatedClient = employee(1L, "Authenticated Client", false);
        Employee selectedClient = employee(2L, "Selected Client", false);
        HistoryForm row = new HistoryForm();
        row.setType("Вывод");
        CollectionForm<BankAccountForm> authenticatedBankAccounts = new CollectionForm<>(Collections.emptyList());
        CollectionForm<BankAccountForm> authenticatedPurseAccounts = new CollectionForm<>(Collections.emptyList());

        when(employeeService.findById(1L)).thenReturn(authenticatedClient);
        when(employeeService.findById(2L)).thenReturn(selectedClient);
        when(historyService.get(eq(authenticatedClient), any(ExpulsionFilter.class))).thenReturn(List.of(row));
        when(historyService.getClientBankAccount(authenticatedClient)).thenReturn(authenticatedBankAccounts);
        when(historyService.getClientPurseAccount(authenticatedClient)).thenReturn(authenticatedPurseAccounts);

        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.export(principal(1L, false), "excel", null, null, 2L, response);

        verify(historyService).getClientBankAccount(authenticatedClient);
        verify(historyService).getClientPurseAccount(authenticatedClient);
        verify(historyService, never()).getClientBankAccount(selectedClient);
        verify(historyService, never()).getClientPurseAccount(selectedClient);
        verify(excelReportWriter).write(
                any(OutputStream.class),
                eq(authenticatedClient),
                eq(List.of(row)),
                eq(authenticatedBankAccounts),
                eq(authenticatedPurseAccounts)
        );
    }

    @Test
    void excelExportDelegatesToBrandedReportWriterWithEmptyBalancesForAdminWithoutSelectedClient() throws Exception {
        Employee admin = employee(1L, "Admin", true);
        HistoryForm row = new HistoryForm();
        row.setType("Вывод");

        when(employeeService.findById(1L)).thenReturn(admin);
        when(historyService.get(eq(admin), any(ExpulsionFilter.class))).thenReturn(List.of(row));

        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.export(principal(1L, true), "excel", null, null, null, response);

        assertThat(response.getContentType()).isEqualTo("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        verify(historyService, never()).getClientBankAccount(any(Employee.class));
        verify(historyService, never()).getClientPurseAccount(any(Employee.class));
        verify(excelReportWriter).write(
                any(OutputStream.class),
                isNull(),
                eq(List.of(row)),
                eq(new CollectionForm<BankAccountForm>(Collections.emptyList())),
                eq(new CollectionForm<BankAccountForm>(Collections.emptyList()))
        );
    }

    @Test
    void exportPdf_shouldEncodeNonAsciiDownloadFilename() throws Exception {
        EmployeePrincipalDto principal = principal(7L, false);
        Employee employee = employee(7L, "Client", false);
        when(employeeService.findById(7L)).thenReturn(employee);
        when(historyService.get(eq(employee), any(ExpulsionFilter.class))).thenReturn(Collections.emptyList());
        when(historyService.getClientBankAccount(employee)).thenReturn(new CollectionForm<>(Collections.emptyList()));
        when(historyService.getClientPurseAccount(employee)).thenReturn(new CollectionForm<>(Collections.emptyList()));

        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.export(principal, "pdf", null, null, null, response);

        String contentDisposition = response.getHeader("Content-Disposition");
        assertThat(contentDisposition)
                .startsWith("inline;")
                .contains("filename*=UTF-8''")
                .doesNotContain("история");
    }

    @Test
    void pdfExportDelegatesToBrandedReportWriterWithSelectedAdminClient() throws Exception {
        Employee admin = employee(1L, "Admin", true);
        Employee client = employee(2L, "Client", false);
        HistoryForm row = new HistoryForm();
        row.setType("Вывод");
        CollectionForm<BankAccountForm> bankAccounts = new CollectionForm<>(Collections.emptyList());
        CollectionForm<BankAccountForm> purseAccounts = new CollectionForm<>(Collections.emptyList());

        when(employeeService.findById(1L)).thenReturn(admin);
        when(employeeService.findById(2L)).thenReturn(client);
        when(historyService.get(eq(admin), any(ExpulsionFilter.class))).thenReturn(List.of(row));
        when(historyService.getClientBankAccount(client)).thenReturn(bankAccounts);
        when(historyService.getClientPurseAccount(client)).thenReturn(purseAccounts);

        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.export(principal(1L, true), "pdf", null, null, 2L, response);

        assertThat(response.getContentType()).isEqualTo("application/pdf");
        verify(pdfReportWriter).write(
                any(OutputStream.class),
                eq(client),
                eq(List.of(row)),
                eq(bankAccounts),
                eq(purseAccounts)
        );
    }

    @Test
    void pdfExportDelegatesToBrandedReportWriterWithEmptyBalancesForAdminWithoutSelectedClient() throws Exception {
        Employee admin = employee(1L, "Admin", true);
        HistoryForm row = new HistoryForm();
        row.setType("Вывод");

        when(employeeService.findById(1L)).thenReturn(admin);
        when(historyService.get(eq(admin), any(ExpulsionFilter.class))).thenReturn(List.of(row));

        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.export(principal(1L, true), "pdf", null, null, null, response);

        assertThat(response.getContentType()).isEqualTo("application/pdf");
        verify(historyService, never()).getClientBankAccount(any(Employee.class));
        verify(historyService, never()).getClientPurseAccount(any(Employee.class));
        verify(pdfReportWriter).write(
                any(OutputStream.class),
                isNull(),
                eq(List.of(row)),
                eq(new CollectionForm<BankAccountForm>(Collections.emptyList())),
                eq(new CollectionForm<BankAccountForm>(Collections.emptyList()))
        );
    }

    @Test
    void pdfExportUsesAuthenticatedClientWhenNonAdminSuppliesAnotherEmployeeId() throws Exception {
        Employee authenticatedClient = employee(1L, "Authenticated Client", false);
        Employee selectedClient = employee(2L, "Selected Client", false);
        HistoryForm row = new HistoryForm();
        row.setType("Вывод");
        CollectionForm<BankAccountForm> authenticatedBankAccounts = new CollectionForm<>(Collections.emptyList());
        CollectionForm<BankAccountForm> authenticatedPurseAccounts = new CollectionForm<>(Collections.emptyList());

        when(employeeService.findById(1L)).thenReturn(authenticatedClient);
        when(employeeService.findById(2L)).thenReturn(selectedClient);
        when(historyService.get(eq(authenticatedClient), any(ExpulsionFilter.class))).thenReturn(List.of(row));
        when(historyService.getClientBankAccount(authenticatedClient)).thenReturn(authenticatedBankAccounts);
        when(historyService.getClientPurseAccount(authenticatedClient)).thenReturn(authenticatedPurseAccounts);

        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.export(principal(1L, false), "pdf", null, null, 2L, response);

        assertThat(response.getContentType()).isEqualTo("application/pdf");
        verify(historyService).getClientBankAccount(authenticatedClient);
        verify(historyService).getClientPurseAccount(authenticatedClient);
        verify(historyService, never()).getClientBankAccount(selectedClient);
        verify(historyService, never()).getClientPurseAccount(selectedClient);
        verify(pdfReportWriter).write(
                any(OutputStream.class),
                eq(authenticatedClient),
                eq(List.of(row)),
                eq(authenticatedBankAccounts),
                eq(authenticatedPurseAccounts)
        );
    }

    @Test
    void statementTemplateEscapesConversionCommission() throws Exception {
        String content = Files.readString(Path.of("src/main/resources/templates/expulsion/index.ftl"));

        assertThat(content)
                .contains("${a.commission?html}")
                .doesNotContain("${a.commission}</div>");
    }

    private EmployeePrincipalDto principal(Long id) {
        return principal(id, true);
    }

    private EmployeePrincipalDto principal(Long id, boolean admin) {
        return EmployeePrincipalDto.builder()
                .id(id)
                .email("user@example.com")
                .fullName("User")
                .phone("000")
                .password("password")
                .enabled(true)
                .authorities(admin
                        ? List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                        : Collections.emptyList())
                .sidebars(Collections.emptyList())
                .build();
    }

    private Employee employee(Long id, String fullName, boolean admin) {
        Employee employee = new Employee();
        ReflectionTestUtils.setField(employee, "id", id);
        employee.setFullName(fullName);
        employee.setPersonalAccountNumber(admin ? "ADMIN" : "72025PPVA000");
        employee.setRoles(Collections.emptySet());
        if (admin) {
            SecurityRole role = new SecurityRole();
            role.setCode("ROLE_ADMIN");
            role.setTitle("Admin");
            employee.setRole(role);
        }
        return employee;
    }
}
