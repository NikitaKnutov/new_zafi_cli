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
import java.io.InputStream;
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
            "Комиссия",
            "Адрес авторизованного кошелька клиента"
    };
    private static final float[] REPORT_COLUMN_WIDTHS = {1.7f, 1.8f, 1.5f, 1.0f, 1.2f, 1.2f, 2.8f};
    private static final BaseColor BRAND_BROWN = new BaseColor(78, 49, 29);
    private static final BaseColor BRAND_GOLD = new BaseColor(216, 178, 122);
    private static final BaseColor BRAND_BEIGE = new BaseColor(247, 240, 231);
    private static final BaseColor TABLE_HEADER = new BaseColor(234, 216, 193);
    private static final String CLASSPATH_UNICODE_FONT = "/fonts/DejaVuSans.ttf";

    public void write(OutputStream outputStream,
                      Employee client,
                      List<HistoryForm> history,
                      CollectionForm<BankAccountForm> bankAccounts,
                      CollectionForm<BankAccountForm> purseAccounts) throws Exception {

        Document document = new Document(PageSize.A4, 28, 28, 24, 28);
        PdfWriter writer = PdfWriter.getInstance(document, outputStream);
        writer.setCloseStream(false);

        boolean opened = false;
        try {
            document.open();
            opened = true;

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
            if (client != null) {
                addBalances(document, bankAccounts, purseAccounts, sectionFont, bodyFont);
            }
        } finally {
            if (opened) {
                document.close();
            }
        }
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
        Paragraph title = new Paragraph(
                client == null ? "История операций" : "История операций: " + nullToEmpty(client.getFullName()),
                titleFont
        );
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(6);
        document.add(title);

        if (client == null) {
            return;
        }

        Paragraph brokerAccount = new Paragraph(
                "Брокерский счет: " + nullToEmpty(client.getPersonalAccountNumber()),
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
            table.addCell(cell(item != null ? item.getCreatedAt() : "", bodyFont, null, Element.ALIGN_LEFT));
            table.addCell(cell(item != null ? item.getType() : "", bodyFont, null, Element.ALIGN_LEFT));
            table.addCell(cell(item != null ? item.getSum() : "", bodyFont, null, Element.ALIGN_RIGHT));
            table.addCell(cell(item != null ? item.getCurrency() : "", bodyFont, null, Element.ALIGN_LEFT));
            table.addCell(cell(item != null ? item.getExchangeRate() : "", bodyFont, null, Element.ALIGN_RIGHT));
            table.addCell(cell(item != null ? item.getCommission() : "", bodyFont, null, Element.ALIGN_RIGHT));
            table.addCell(cell(
                    item != null ? item.getAuthorizedWalletAddress() : "",
                    bodyFont,
                    null,
                    Element.ALIGN_LEFT
            ));
        }

        document.add(table);
    }

    private void addBalances(Document document,
                             CollectionForm<BankAccountForm> bankAccounts,
                             CollectionForm<BankAccountForm> purseAccounts,
                             Font sectionFont,
                             Font bodyFont) throws Exception {

        Paragraph title = new Paragraph("Сальдо на конец периода", sectionFont);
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
            String currency = row != null && row.getCurrency() != null ? row.getCurrency().getTitle() : "";
            table.addCell(balanceCell(label + ": " + nullToEmpty(currency), bodyFont));
            table.addCell(balanceCell(row != null ? row.getSum() : "", bodyFont));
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
        try (InputStream fontStream = ExpulsionPdfReportWriter.class.getResourceAsStream(CLASSPATH_UNICODE_FONT)) {
            if (fontStream != null) {
                log.info("Loading PDF font from classpath resource {}", CLASSPATH_UNICODE_FONT);
                byte[] fontBytes = fontStream.readAllBytes();
                return BaseFont.createFont("DejaVuSans.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, fontBytes, null);
            }
        } catch (Exception ex) {
            log.warn("Unable to load font {} for PDF report", CLASSPATH_UNICODE_FONT, ex);
        }

        String[] candidates = {
                "src/main/resources/fonts/DejaVuSans.ttf",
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

        throw new IOException("No Unicode TTF font found for PDF report");
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
