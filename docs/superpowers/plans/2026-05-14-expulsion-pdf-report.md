# Expulsion PDF Report Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace `/expulsion/export?format=pdf` with a portrait A4 branded ZAFIRAN report while leaving Excel export unchanged.

**Architecture:** Keep `/expulsion` request handling in `ExpulsionController`, but move PDF construction to a focused Spring component. Extend `HistoryForm` with the report-only wallet address field because the current service already maps `History` entities to this form and the UI can ignore the extra property.

**Tech Stack:** Spring Boot 3.3.5, Java 17, iText 5.5.13.3, JUnit 5, AssertJ, Mockito.

---

## File Structure

- Modify `src/main/java/kg/addtech/brokersclient/form/requisites/HistoryForm.java`
  - Add `authorizedWalletAddress`.
  - Populate it only for `ActionType.CRYPTO_OUTPUT` from `History.purseRequisites.addressCrypto`.

- Modify `src/main/java/kg/addtech/brokersclient/service/HistoryService.java`
  - Fetch join `purseRequisites` so report wallet mapping happens while rows are being mapped.

- Create `src/test/java/kg/addtech/brokersclient/form/requisites/HistoryFormTest.java`
  - Unit tests for wallet address mapping.

- Create `src/main/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriter.java`
  - Own all iText PDF generation, fonts, branded header, operation table, and balance section.

- Create `src/test/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriterTest.java`
  - Smoke-test PDF generation with minimal report data.

- Modify `src/main/java/kg/addtech/brokersclient/controller/web/ExpulsionController.java`
  - Inject the writer.
  - Remove old PDF table constants and iText helper methods from the controller.
  - Resolve report client and balances before delegating PDF writing.

---

### Task 1: Add Wallet Address to HistoryForm

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/form/requisites/HistoryForm.java`
- Modify: `src/main/java/kg/addtech/brokersclient/service/HistoryService.java`
- Create: `src/test/java/kg/addtech/brokersclient/form/requisites/HistoryFormTest.java`

- [ ] **Step 1: Write failing tests for wallet address mapping**

Create `src/test/java/kg/addtech/brokersclient/form/requisites/HistoryFormTest.java`:

```java
package kg.addtech.brokersclient.form.requisites;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.History;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.enumerated.HistoryStatus;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class HistoryFormTest {

    @Test
    void cryptoOutputUsesClientAuthorizedWalletAddress() {
        History history = baseHistory(ActionType.CRYPTO_OUTPUT);
        CryptoRequisites requisites = new CryptoRequisites();
        requisites.setAddressCrypto("TX7AUeuMjbVwJK7fC3db72vmuPJ3SR3tBA");
        history.setPurseRequisites(requisites);

        HistoryForm form = new HistoryForm(history);

        assertThat(form.getAuthorizedWalletAddress())
                .isEqualTo("TX7AUeuMjbVwJK7fC3db72vmuPJ3SR3tBA");
    }

    @Test
    void nonCryptoOutputLeavesAuthorizedWalletAddressBlank() {
        History history = baseHistory(ActionType.OUTPUT);

        HistoryForm form = new HistoryForm(history);

        assertThat(form.getAuthorizedWalletAddress()).isEmpty();
    }

    @Test
    void cryptoInputLeavesAuthorizedWalletAddressBlank() {
        History history = baseHistory(ActionType.CRYPTO_INPUT);
        CryptoRequisites requisites = new CryptoRequisites();
        requisites.setAddressCrypto("input-wallet");
        history.setPurseRequisites(requisites);

        HistoryForm form = new HistoryForm(history);

        assertThat(form.getAuthorizedWalletAddress()).isEmpty();
    }

    private History baseHistory(ActionType type) {
        Employee client = new Employee();
        client.setFullName("ОсОО \"Мартэн Файнэнс\"");

        CommonReference currency = new CommonReference();
        currency.setTitle("USDT");

        History history = History.builder()
                .type(type)
                .client(client)
                .currency(currency)
                .sum(new BigDecimal("100.00"))
                .status(HistoryStatus.EXECUTED)
                .build();
        ReflectionTestUtils.setField(history, "createdAt", LocalDateTime.of(2026, 4, 22, 20, 25));
        return history;
    }
}
```

- [ ] **Step 2: Run the focused failing test**

Run:

```bash
mvn test -Dtest=HistoryFormTest
```

Expected: compilation fails because `HistoryForm#getAuthorizedWalletAddress()` does not exist.

- [ ] **Step 3: Add the field and mapping**

In `src/main/java/kg/addtech/brokersclient/form/requisites/HistoryForm.java`, add the field near the other string fields:

```java
String authorizedWalletAddress;
```

At the end of the constructor, before it returns, add:

```java
        if (entity.getType().equals(ActionType.CRYPTO_OUTPUT)
                && entity.getPurseRequisites() != null
                && entity.getPurseRequisites().getAddressCrypto() != null) {
            this.authorizedWalletAddress = entity.getPurseRequisites().getAddressCrypto();
        } else {
            this.authorizedWalletAddress = "";
        }
```

- [ ] **Step 4: Fetch join purse requisites for report mapping**

In `src/main/java/kg/addtech/brokersclient/service/HistoryService.java`, add a fetch join for `purseRequisites` in `findHistoryForms`:

```java
                .leftJoin(root.purseRequisites).fetchJoin()
```

The query block should include this sequence:

```java
                .leftJoin(root.client).fetchJoin()
                .leftJoin(root.currency).fetchJoin()
                .leftJoin(root.conversion).fetchJoin()
                .leftJoin(root.input).fetchJoin()
                .leftJoin(root.output).fetchJoin()
                .leftJoin(root.purseRequisites).fetchJoin()
```

- [ ] **Step 5: Run the focused test again**

Run:

```bash
mvn test -Dtest=HistoryFormTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 6: Commit Task 1**

Run:

```bash
git add src/main/java/kg/addtech/brokersclient/form/requisites/HistoryForm.java src/main/java/kg/addtech/brokersclient/service/HistoryService.java src/test/java/kg/addtech/brokersclient/form/requisites/HistoryFormTest.java
git commit -m "Add authorized wallet to expulsion history rows"
```

---

### Task 2: Create the Branded PDF Report Writer

**Files:**
- Create: `src/main/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriter.java`
- Create: `src/test/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriterTest.java`

- [ ] **Step 1: Write a failing PDF smoke test**

Create `src/test/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriterTest.java`:

```java
package kg.addtech.brokersclient.service.report;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.form.BankAccountForm;
import kg.addtech.brokersclient.form.CollectionForm;
import kg.addtech.brokersclient.form.requisites.HistoryForm;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExpulsionPdfReportWriterTest {

    @Test
    void writesNonEmptyBrandedPdfReport() throws Exception {
        ExpulsionPdfReportWriter writer = new ExpulsionPdfReportWriter();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Employee client = new Employee();
        client.setFullName("ОсОО \"Мартэн Файнэнс\"");
        client.setPersonalAccountNumber("72025PPVA000");

        HistoryForm row = new HistoryForm();
        row.setCreatedAt("22.04.2026 20:25");
        row.setType("Вывод - Крипто");
        row.setSum("-452,745.13");
        row.setCurrency("USDT");
        row.setExchangeRate("");
        row.setAuthorizedWalletAddress("TX7AUeuMjbVwJK7fC3db72vmuPJ3SR3tBA");

        CommonReference som = new CommonReference();
        som.setTitle("СОМ");
        BankAccountForm bankBalance = new BankAccountForm();
        bankBalance.setCurrency(som);
        bankBalance.setSum("0");
        bankBalance.setAvailableSum("0");
        bankBalance.setBlockedSum("0");

        CommonReference usdt = new CommonReference();
        usdt.setTitle("USDT");
        BankAccountForm cryptoBalance = new BankAccountForm();
        cryptoBalance.setCurrency(usdt);
        cryptoBalance.setSum("0");
        cryptoBalance.setAvailableSum("0");
        cryptoBalance.setBlockedSum("0");

        writer.write(
                outputStream,
                client,
                List.of(row),
                new CollectionForm<>(List.of(bankBalance)),
                new CollectionForm<>(List.of(cryptoBalance))
        );

        byte[] pdf = outputStream.toByteArray();
        assertThat(pdf).startsWith("%PDF".getBytes());
        assertThat(pdf.length).isGreaterThan(1_000);
    }
}
```

- [ ] **Step 2: Run the focused failing test**

Run:

```bash
mvn test -Dtest=ExpulsionPdfReportWriterTest
```

Expected: compilation fails because `ExpulsionPdfReportWriter` does not exist.

- [ ] **Step 3: Implement the report writer**

Create `src/main/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriter.java`:

```java
package kg.addtech.brokersclient.service.report;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.form.BankAccountForm;
import kg.addtech.brokersclient.form.CollectionForm;
import kg.addtech.brokersclient.form.requisites.HistoryForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
public class ExpulsionPdfReportWriter {

    private static final Logger log = LoggerFactory.getLogger(ExpulsionPdfReportWriter.class);

    private static final String[] REPORT_HEADERS = {
            "Дата операции",
            "Тип операции",
            "Сумма",
            "Валюта",
            "Курс обмена",
            "Адрес авторизованного кошелька клиента"
    };
    private static final float[] REPORT_COLUMN_WIDTHS = {1.7f, 1.8f, 1.5f, 1.0f, 1.2f, 2.8f};
    private static final BaseColor BRAND_BROWN = new BaseColor(78, 49, 29);
    private static final BaseColor BRAND_GOLD = new BaseColor(216, 178, 122);
    private static final BaseColor BRAND_BEIGE = new BaseColor(247, 240, 231);
    private static final BaseColor TABLE_HEADER = new BaseColor(234, 216, 193);

    public void write(OutputStream outputStream,
                      Employee client,
                      List<HistoryForm> history,
                      CollectionForm<BankAccountForm> bankAccounts,
                      CollectionForm<BankAccountForm> purseAccounts) throws Exception {

        Document document = new Document(PageSize.A4, 28, 28, 24, 28);
        PdfWriter writer = PdfWriter.getInstance(document, outputStream);
        document.open();

        BaseFont baseFont = createUnicodeBaseFont();
        Font logoFont = new Font(baseFont, 28, Font.BOLD, BRAND_BROWN);
        Font titleFont = new Font(baseFont, 13, Font.BOLD, BaseColor.BLACK);
        Font sectionFont = new Font(baseFont, 10, Font.BOLD, BaseColor.BLACK);
        Font bodyFont = new Font(baseFont, 8, Font.NORMAL, BaseColor.BLACK);
        Font smallFont = new Font(baseFont, 7, Font.NORMAL, BaseColor.BLACK);
        Font headerFont = new Font(baseFont, 7, Font.BOLD, BaseColor.BLACK);

        drawHeaderBackground(writer, document);
        addHeader(document, logoFont, smallFont);
        addTitle(document, client, titleFont, bodyFont);
        addHistoryTable(document, Objects.requireNonNullElse(history, Collections.emptyList()), bodyFont, headerFont);
        addBalances(document, bankAccounts, purseAccounts, sectionFont, bodyFont);

        document.close();
    }

    private void drawHeaderBackground(PdfWriter writer, Document document) {
        Rectangle page = document.getPageSize();
        writer.getDirectContentUnder().setColorFill(BRAND_BEIGE);
        writer.getDirectContentUnder().rectangle(0, page.getTop() - 120, page.getRight(), 120);
        writer.getDirectContentUnder().fill();

        writer.getDirectContentUnder().setColorFill(BRAND_GOLD);
        writer.getDirectContentUnder().roundRectangle(page.getRight() - 150, page.getTop() - 132, 180, 150, 46);
        writer.getDirectContentUnder().fill();
    }

    private void addHeader(Document document, Font logoFont, Font smallFont) throws Exception {
        PdfPTable header = new PdfPTable(2);
        header.setWidthPercentage(100);
        header.setWidths(new float[]{1.2f, 1.8f});
        header.getDefaultCell().setBorder(PdfPCell.NO_BORDER);

        PdfPCell logoCell = noBorderCell("ZAFIRAN", logoFont);
        logoCell.setVerticalAlignment(Element.ALIGN_TOP);
        header.addCell(logoCell);

        PdfPCell requisitesCell = noBorderCell(
                "Р/Н: 315749-3301-ООО\n"
                        + "ИНН: 03004202510318\n"
                        + "Юридический адрес: Кыргызская Республика, город Бишкек, Первомайский район, "
                        + "улица Раззакова дом 19, этаж 12, офис 1203\n"
                        + "E-mail: zafiran.kg@gmail.com\n"
                        + "Контактный телефон: +996555889122",
                smallFont
        );
        requisitesCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        requisitesCell.setLeading(9f, 1f);
        header.addCell(requisitesCell);

        document.add(header);
        document.add(Chunk.NEWLINE);
    }

    private void addTitle(Document document, Employee client, Font titleFont, Font bodyFont) throws Exception {
        Paragraph title = new Paragraph("История операций: " + nullToEmpty(client != null ? client.getFullName() : ""), titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(6);
        document.add(title);

        Paragraph brokerAccount = new Paragraph(
                "Брокерский счет: " + nullToEmpty(client != null ? client.getPersonalAccountNumber() : ""),
                bodyFont
        );
        brokerAccount.setAlignment(Element.ALIGN_CENTER);
        brokerAccount.setSpacingAfter(12);
        document.add(brokerAccount);
    }

    private void addHistoryTable(Document document,
                                 List<HistoryForm> history,
                                 Font bodyFont,
                                 Font headerFont) throws Exception {

        PdfPTable table = new PdfPTable(REPORT_HEADERS.length);
        table.setWidthPercentage(100);
        table.setWidths(REPORT_COLUMN_WIDTHS);
        table.setHeaderRows(1);
        table.setSplitLate(false);
        table.setSplitRows(true);

        for (String header : REPORT_HEADERS) {
            table.addCell(cell(header, headerFont, TABLE_HEADER, Element.ALIGN_CENTER));
        }

        for (HistoryForm item : history) {
            table.addCell(cell(item.getCreatedAt(), bodyFont, null, Element.ALIGN_LEFT));
            table.addCell(cell(item.getType(), bodyFont, null, Element.ALIGN_LEFT));
            table.addCell(cell(item.getSum(), bodyFont, null, Element.ALIGN_RIGHT));
            table.addCell(cell(item.getCurrency(), bodyFont, null, Element.ALIGN_LEFT));
            table.addCell(cell(item.getExchangeRate(), bodyFont, null, Element.ALIGN_RIGHT));
            table.addCell(cell(item.getAuthorizedWalletAddress(), bodyFont, null, Element.ALIGN_LEFT));
        }

        document.add(table);
    }

    private void addBalances(Document document,
                             CollectionForm<BankAccountForm> bankAccounts,
                             CollectionForm<BankAccountForm> purseAccounts,
                             Font sectionFont,
                             Font bodyFont) throws Exception {

        Paragraph title = new Paragraph("С-до на конец периода", sectionFont);
        title.setSpacingBefore(14);
        title.setSpacingAfter(6);
        document.add(title);

        PdfPTable balances = new PdfPTable(2);
        balances.setWidthPercentage(60);
        balances.setHorizontalAlignment(Element.ALIGN_LEFT);
        balances.setWidths(new float[]{1.8f, 1.2f});

        addBalanceRows(balances, "Валюта", bankAccounts, bodyFont);
        addBalanceRows(balances, "ВА", purseAccounts, bodyFont);

        document.add(balances);
    }

    private void addBalanceRows(PdfPTable table,
                                String label,
                                CollectionForm<BankAccountForm> accounts,
                                Font bodyFont) {

        Collection<BankAccountForm> rows = accounts != null && accounts.getCollection() != null
                ? accounts.getCollection()
                : Collections.emptyList();

        if (rows.isEmpty()) {
            table.addCell(balanceCell(label + ":", bodyFont));
            table.addCell(balanceCell("", bodyFont));
            return;
        }

        for (BankAccountForm row : rows) {
            String currency = row.getCurrency() != null ? row.getCurrency().getTitle() : "";
            table.addCell(balanceCell(label + ": " + currency, bodyFont));
            table.addCell(balanceCell(row.getSum(), bodyFont));
        }
    }

    private PdfPCell noBorderCell(String value, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(nullToEmpty(value), font));
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.setPadding(2);
        return cell;
    }

    private PdfPCell balanceCell(String value, Font font) {
        PdfPCell cell = noBorderCell(value, font);
        cell.setPaddingBottom(4);
        return cell;
    }

    private PdfPCell cell(String value, Font font, BaseColor backgroundColor, int horizontalAlignment) {
        PdfPCell cell = new PdfPCell(new Phrase(nullToEmpty(value), font));
        cell.setPadding(4);
        cell.setHorizontalAlignment(horizontalAlignment);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setNoWrap(false);
        if (backgroundColor != null) {
            cell.setBackgroundColor(backgroundColor);
        }
        return cell;
    }

    private BaseFont createUnicodeBaseFont() throws IOException {
        String[] candidates = {
                "/System/Library/Fonts/Supplemental/Arial.ttf",
                "/Library/Fonts/Arial.ttf",
                "/usr/share/fonts/google-noto/NotoSans-Regular.ttf",
                "/usr/share/fonts/google-noto/NotoSans.ttf",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
                "/usr/share/fonts/dejavu-sans-fonts/DejaVuSans.ttf",
                "/usr/share/fonts/dejavu-serif-fonts/DejaVuSerif.ttf"
        };

        for (String path : candidates) {
            java.io.File fontFile = new java.io.File(path);
            if (fontFile.exists()) {
                try {
                    log.info("Loading PDF font from {}", path);
                    return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                } catch (Exception ex) {
                    log.warn("Unable to load font {} for PDF report", path, ex);
                }
            }
        }

        log.warn("No Unicode TTF font found for PDF report, falling back to Helvetica");
        try {
            return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
        } catch (Exception e) {
            throw new IOException("Failed to load fallback PDF font", e);
        }
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
```

- [ ] **Step 4: Run the focused PDF writer test**

Run:

```bash
mvn test -Dtest=ExpulsionPdfReportWriterTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 5: Commit Task 2**

Run:

```bash
git add src/main/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriter.java src/test/java/kg/addtech/brokersclient/service/report/ExpulsionPdfReportWriterTest.java
git commit -m "Add branded expulsion PDF writer"
```

---

### Task 3: Wire PDF Writer into ExpulsionController

**Files:**
- Modify: `src/main/java/kg/addtech/brokersclient/controller/web/ExpulsionController.java`
- Test: `src/test/java/kg/addtech/brokersclient/controller/web/ExpulsionControllerTest.java`

- [ ] **Step 1: Add controller test for PDF export delegation**

Create `src/test/java/kg/addtech/brokersclient/controller/web/ExpulsionControllerTest.java`:

```java
package kg.addtech.brokersclient.controller.web;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.form.CollectionForm;
import kg.addtech.brokersclient.form.ExpulsionFilter;
import kg.addtech.brokersclient.form.requisites.HistoryForm;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.report.ExpulsionPdfReportWriter;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExpulsionControllerTest {

    private final HistoryService historyService = mock(HistoryService.class);
    private final EmployeeService employeeService = mock(EmployeeService.class);
    private final ExpulsionPdfReportWriter pdfReportWriter = mock(ExpulsionPdfReportWriter.class);
    private final ExpulsionController controller = new ExpulsionController(
            historyService,
            employeeService,
            pdfReportWriter
    );

    @Test
    void pdfExportDelegatesToBrandedReportWriterWithSelectedAdminClient() throws Exception {
        Employee admin = employee("Admin", true);
        Employee client = employee("Client", false);
        HistoryForm row = new HistoryForm();
        row.setType("Вывод");

        when(employeeService.findById(1L)).thenReturn(admin);
        when(employeeService.findById(2L)).thenReturn(client);
        when(historyService.get(eq(admin), any(ExpulsionFilter.class))).thenReturn(List.of(row));
        when(historyService.getClientBankAccount(client)).thenReturn(new CollectionForm<>(Collections.emptyList()));
        when(historyService.getClientPurseAccount(client)).thenReturn(new CollectionForm<>(Collections.emptyList()));

        MockHttpServletResponse response = new MockHttpServletResponse();

        controller.export(principal(1L), "pdf", null, null, 2L, response);

        assertThat(response.getContentType()).isEqualTo("application/pdf");
        verify(pdfReportWriter).write(
                any(),
                eq(client),
                eq(List.of(row)),
                any(CollectionForm.class),
                any(CollectionForm.class)
        );
    }

    private EmployeePrincipalDto principal(Long id) {
        return EmployeePrincipalDto.builder()
                .id(id)
                .email("user@example.com")
                .fullName("User")
                .phone("000")
                .password("password")
                .enabled(true)
                .authorities(Collections.emptyList())
                .sidebars(Collections.emptyList())
                .build();
    }

    private Employee employee(String fullName, boolean admin) {
        Employee employee = new Employee();
        employee.setFullName(fullName);
        employee.setPersonalAccountNumber(admin ? "ADMIN" : "72025PPVA000");
        employee.setRoles(Collections.emptySet());
        if (admin) {
            kg.addtech.brokersclient.entity.security.SecurityRole role =
                    new kg.addtech.brokersclient.entity.security.SecurityRole();
            role.setCode("ROLE_ADMIN");
            role.setTitle("Admin");
            employee.setRole(role);
        }
        return employee;
    }
}
```

- [ ] **Step 2: Run the focused failing controller test**

Run:

```bash
mvn test -Dtest=ExpulsionControllerTest
```

Expected: compilation fails because `ExpulsionController` does not accept `ExpulsionPdfReportWriter`.

- [ ] **Step 3: Update controller dependencies and imports**

In `src/main/java/kg/addtech/brokersclient/controller/web/ExpulsionController.java`:

Remove iText imports:

```java
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
```

Add:

```java
import kg.addtech.brokersclient.form.BankAccountForm;
import kg.addtech.brokersclient.service.report.ExpulsionPdfReportWriter;
```

Remove unused imports:

```java
import java.time.format.DateTimeParseException;
```

Add the field:

```java
    ExpulsionPdfReportWriter pdfReportWriter;
```

Remove these old constants:

```java
    private static final String[] HISTORY_EXPORT_HEADERS = {
            "Дата операции", "Тип операции", "Сумма", "Валюта", "Курс обмена", "Пользователь"
    };
    private static final float[] HISTORY_PDF_COLUMN_WIDTHS = {2.1f, 2.4f, 1.4f, 1.8f, 1.3f, 2.3f};
```

- [ ] **Step 4: Replace PDF export method**

Replace the current PDF branch call:

```java
            exportToPdf(history, employee, response);
```

with:

```java
            Employee reportClient = filter.getEmployee() != null ? filter.getEmployee() : employee;
            boolean adminWithoutSelectedClient = employee.hasRole("ROLE_ADMIN") && filter.getEmployee() == null;
            CollectionForm<BankAccountForm> bankAccounts = adminWithoutSelectedClient
                    ? new CollectionForm<>(Collections.emptyList())
                    : historyService.getClientBankAccount(reportClient);
            CollectionForm<BankAccountForm> purseAccounts = adminWithoutSelectedClient
                    ? new CollectionForm<>(Collections.emptyList())
                    : historyService.getClientPurseAccount(reportClient);
            exportToPdf(history, reportClient, bankAccounts, purseAccounts, response);
```

Replace the existing `exportToPdf` method with:

```java
    private void exportToPdf(List<HistoryForm> history,
                             Employee reportClient,
                             CollectionForm<BankAccountForm> bankAccounts,
                             CollectionForm<BankAccountForm> purseAccounts,
                             HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "inline; filename=история_операций_" + new SimpleDateFormat("dd.MM.yyyy").format(new Date()) + ".pdf");

        try {
            pdfReportWriter.write(response.getOutputStream(), reportClient, history, bankAccounts, purseAccounts);
        } catch (Exception e) {
            log.error("Error generating PDF export", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
```

Delete the old controller methods:

```java
    private void writeHistoryPdf(List<HistoryForm> history, Employee employee, HttpServletResponse response) throws Exception
    private PdfPCell createPdfCell(String value, Font font, BaseColor backgroundColor, int horizontalAlignment)
    private BaseFont createUnicodeBaseFont() throws IOException
```

- [ ] **Step 5: Run the focused controller test**

Run:

```bash
mvn test -Dtest=ExpulsionControllerTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 6: Commit Task 3**

Run:

```bash
git add src/main/java/kg/addtech/brokersclient/controller/web/ExpulsionController.java src/test/java/kg/addtech/brokersclient/controller/web/ExpulsionControllerTest.java
git commit -m "Wire branded PDF report into expulsion export"
```

---

### Task 4: Verify Existing Export UI Contract

**Files:**
- Inspect: `src/main/resources/templates/expulsion/index.ftl`
- Modify only if focused verification reveals a broken parameter name.

- [ ] **Step 1: Inspect current export modal**

Run:

```bash
sed -n '130,210p' src/main/resources/templates/expulsion/index.ftl
```

Expected: the modal still sends `/expulsion/export?format=pdf` when the PDF radio button is selected.

- [ ] **Step 2: Confirm no UI change is needed**

If the JavaScript still builds this URL, leave the template unchanged:

```javascript
var url = '/expulsion/export?format=' + format;
```

Expected: no file changes for this task.

- [ ] **Step 3: Commit only if the template needed a parameter fix**

If no template change was required, skip this commit. If a parameter fix was required, run:

```bash
git add src/main/resources/templates/expulsion/index.ftl
git commit -m "Keep expulsion PDF export parameters aligned"
```

---

### Task 5: Full Verification

**Files:**
- Verify all changed files from Tasks 1-4.

- [ ] **Step 1: Run focused unit tests**

Run:

```bash
mvn test -Dtest=HistoryFormTest,ExpulsionPdfReportWriterTest,ExpulsionControllerTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 2: Run the broader existing test subset for touched areas**

Run:

```bash
mvn test -Dtest=HistoryFormTest,ExpulsionPdfReportWriterTest,ExpulsionControllerTest,ConversionControllerTest,MoneyValueTest
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 3: Check working tree**

Run:

```bash
git status --short
```

Expected: only intentional files are modified or the tree is clean after task commits. The `.superpowers/` directory from brainstorming may remain untracked and should not be committed.

- [ ] **Step 4: Optional manual PDF check against running app**

If the app is already running at `http://localhost:8080`, open:

```text
http://localhost:8080/expulsion
```

Then export PDF from the modal.

Expected visual result:

- Portrait A4.
- ZAFIRAN header and company requisites at top.
- `История операций: <client>`.
- `Брокерский счет: <personalAccountNumber>`.
- Six report columns, including `Адрес авторизованного кошелька клиента`.
- Wallet address appears only for crypto withdrawals.
- End-of-period balances appear below the table.

- [ ] **Step 5: Final commit check**

Run:

```bash
git log --oneline -5
```

Expected: recent commits include the spec commit plus implementation commits from Tasks 1-3.

---

## Self-Review

Spec coverage:

- PDF replacement is covered by Tasks 2 and 3.
- Excel preservation is covered by Task 3 because `exportToExcel` is left unchanged.
- iText-only implementation is covered by Task 2.
- Portrait branded header and requisites are covered by Task 2.
- Broker account behavior is covered by Task 2.
- Wallet address behavior is covered by Task 1.
- Admin without selected client behavior is covered by Task 3.
- Tests are covered by Tasks 1, 2, 3, and 5.

Placeholder scan:

- No deferred implementation markers are present.
- All code-changing steps include concrete code.

Type consistency:

- `HistoryForm.authorizedWalletAddress` is introduced in Task 1 and consumed by Task 2.
- `ExpulsionPdfReportWriter.write(OutputStream, Employee, List<HistoryForm>, CollectionForm<BankAccountForm>, CollectionForm<BankAccountForm>)` is introduced in Task 2 and used by Task 3.
- `CollectionForm<BankAccountForm>` is already used by `ExpulsionController` and `HistoryService`.
