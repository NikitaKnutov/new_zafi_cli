package kg.addtech.brokersclient.service.report;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.form.BankAccountForm;
import kg.addtech.brokersclient.form.CollectionForm;
import kg.addtech.brokersclient.form.requisites.HistoryForm;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
public class ExpulsionExcelReportWriter {

    private static final String[] REPORT_HEADERS = {
            "Дата операции",
            "Тип операции",
            "Сумма",
            "Валюта",
            "Курс обмена",
            "Комиссия",
            "Адрес авторизованного кошелька клиента"
    };

    public void write(OutputStream outputStream,
                      Employee client,
                      List<HistoryForm> history,
                      CollectionForm<BankAccountForm> bankAccounts,
                      CollectionForm<BankAccountForm> purseAccounts) throws IOException {

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("История операций");
            Styles styles = new Styles(workbook);

            int rowIndex = 0;
            rowIndex = addHeader(sheet, rowIndex, styles);
            rowIndex = addTitle(sheet, rowIndex, client, styles);
            rowIndex = addHistoryTable(sheet, rowIndex, Objects.requireNonNullElse(history, Collections.emptyList()), styles);
            if (client != null) {
                rowIndex++;
                addBalances(sheet, rowIndex, bankAccounts, purseAccounts, styles);
            }

            sheet.createFreezePane(0, 8);
            for (int column = 0; column < REPORT_HEADERS.length; column++) {
                sheet.autoSizeColumn(column);
            }
            sheet.setColumnWidth(6, Math.max(sheet.getColumnWidth(6), 13_000));

            workbook.write(outputStream);
        }
    }

    private int addHeader(XSSFSheet sheet, int rowIndex, Styles styles) {
        XSSFRow logoRow = sheet.createRow(rowIndex++);
        logoRow.setHeightInPoints(28);
        merge(sheet, 0, 0, 0, 1);
        setCell(logoRow, 0, "ZAFIRAN", styles.logo);

        XSSFRow requisitesStart = sheet.getRow(0);
        merge(sheet, 0, 0, 2, 6);
        setCell(requisitesStart, 2, "Р/Н: 315749-3301-ООО", styles.requisites);

        setMergedRow(sheet, rowIndex++, 2, 6, "ИНН: 03004202510318", styles.requisites);
        setMergedRow(sheet, rowIndex++, 2, 6,
                "Юридический адрес: Кыргызская Республика, город Бишкек, Первомайский район, "
                        + "улица Раззакова дом 19, этаж 12, офис 1203",
                styles.requisites
        );
        setMergedRow(sheet, rowIndex++, 2, 6, "E-mail: zafiran.kg@gmail.com", styles.requisites);
        setMergedRow(sheet, rowIndex++, 2, 6, "Контактный телефон: +996555889122", styles.requisites);
        return rowIndex + 1;
    }

    private int addTitle(XSSFSheet sheet, int rowIndex, Employee client, Styles styles) {
        XSSFRow titleRow = sheet.createRow(rowIndex++);
        merge(sheet, titleRow.getRowNum(), titleRow.getRowNum(), 0, 6);
        setCell(
                titleRow,
                0,
                client == null ? "История операций" : "История операций: " + nullToEmpty(client.getFullName()),
                styles.title
        );

        if (client == null) {
            return rowIndex + 1;
        }

        XSSFRow brokerRow = sheet.createRow(rowIndex++);
        merge(sheet, brokerRow.getRowNum(), brokerRow.getRowNum(), 0, 6);
        setCell(brokerRow, 0, "Брокерский счет: " + nullToEmpty(client.getPersonalAccountNumber()), styles.center);
        return rowIndex + 1;
    }

    private int addHistoryTable(XSSFSheet sheet, int rowIndex, List<HistoryForm> history, Styles styles) {
        XSSFRow headerRow = sheet.createRow(rowIndex++);
        for (int column = 0; column < REPORT_HEADERS.length; column++) {
            setCell(headerRow, column, REPORT_HEADERS[column], styles.tableHeader);
        }

        for (HistoryForm item : history) {
            XSSFRow row = sheet.createRow(rowIndex++);
            setCell(row, 0, item != null ? item.getCreatedAt() : "", styles.tableCell);
            setCell(row, 1, item != null ? item.getType() : "", styles.tableCell);
            setCell(row, 2, item != null ? item.getSum() : "", styles.tableCellRight);
            setCell(row, 3, item != null ? item.getCurrency() : "", styles.tableCell);
            setCell(row, 4, item != null ? item.getExchangeRate() : "", styles.tableCellRight);
            setCell(row, 5, item != null ? item.getCommission() : "", styles.tableCellRight);
            setCell(row, 6, item != null ? item.getAuthorizedWalletAddress() : "", styles.tableCell);
        }
        return rowIndex;
    }

    private void addBalances(XSSFSheet sheet,
                             int rowIndex,
                             CollectionForm<BankAccountForm> bankAccounts,
                             CollectionForm<BankAccountForm> purseAccounts,
                             Styles styles) {

        XSSFRow titleRow = sheet.createRow(rowIndex++);
        merge(sheet, titleRow.getRowNum(), titleRow.getRowNum(), 0, 1);
        setCell(titleRow, 0, "Сальдо на конец периода", styles.section);

        rowIndex = addBalanceRows(sheet, rowIndex, "Валюта", bankAccounts, styles);
        addBalanceRows(sheet, rowIndex, "ВА", purseAccounts, styles);
    }

    private int addBalanceRows(XSSFSheet sheet,
                               int rowIndex,
                               String label,
                               CollectionForm<BankAccountForm> accounts,
                               Styles styles) {

        Collection<BankAccountForm> rows = accounts != null && accounts.getCollection() != null
                ? accounts.getCollection()
                : Collections.emptyList();

        if (rows.isEmpty()) {
            XSSFRow row = sheet.createRow(rowIndex++);
            setCell(row, 0, label + ":", styles.balanceLabel);
            setCell(row, 1, "", styles.balanceValue);
            return rowIndex;
        }

        for (BankAccountForm item : rows) {
            XSSFRow row = sheet.createRow(rowIndex++);
            String currency = item != null && item.getCurrency() != null ? item.getCurrency().getTitle() : "";
            setCell(row, 0, label + ": " + nullToEmpty(currency), styles.balanceLabel);
            setCell(row, 1, item != null ? item.getSum() : "", styles.balanceValue);
        }
        return rowIndex;
    }

    private void setMergedRow(XSSFSheet sheet, int rowIndex, int firstColumn, int lastColumn, String value, CellStyle style) {
        XSSFRow row = sheet.createRow(rowIndex);
        merge(sheet, rowIndex, rowIndex, firstColumn, lastColumn);
        setCell(row, firstColumn, value, style);
    }

    private void setCell(XSSFRow row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(nullToEmpty(value));
        cell.setCellStyle(style);
    }

    private void merge(XSSFSheet sheet, int firstRow, int lastRow, int firstColumn, int lastColumn) {
        sheet.addMergedRegion(new CellRangeAddress(firstRow, lastRow, firstColumn, lastColumn));
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static class Styles {

        final CellStyle logo;
        final CellStyle requisites;
        final CellStyle title;
        final CellStyle center;
        final CellStyle section;
        final CellStyle tableHeader;
        final CellStyle tableCell;
        final CellStyle tableCellRight;
        final CellStyle balanceLabel;
        final CellStyle balanceValue;

        Styles(XSSFWorkbook workbook) {
            this.logo = workbook.createCellStyle();
            Font logoFont = workbook.createFont();
            logoFont.setBold(true);
            logoFont.setFontHeightInPoints((short) 24);
            logoFont.setColor(IndexedColors.BROWN.getIndex());
            logo.setFont(logoFont);
            logo.setFillForegroundColor(IndexedColors.LEMON_CHIFFON.getIndex());
            logo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            logo.setVerticalAlignment(VerticalAlignment.CENTER);

            this.requisites = workbook.createCellStyle();
            requisites.setWrapText(true);
            requisites.setAlignment(HorizontalAlignment.RIGHT);
            requisites.setFillForegroundColor(IndexedColors.LEMON_CHIFFON.getIndex());
            requisites.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            this.title = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            title.setFont(titleFont);
            title.setAlignment(HorizontalAlignment.CENTER);

            this.center = workbook.createCellStyle();
            center.setAlignment(HorizontalAlignment.CENTER);

            this.section = workbook.createCellStyle();
            Font sectionFont = workbook.createFont();
            sectionFont.setBold(true);
            section.setFont(sectionFont);

            this.tableHeader = workbook.createCellStyle();
            Font tableHeaderFont = workbook.createFont();
            tableHeaderFont.setBold(true);
            tableHeader.setFont(tableHeaderFont);
            tableHeader.setWrapText(true);
            tableHeader.setAlignment(HorizontalAlignment.CENTER);
            tableHeader.setVerticalAlignment(VerticalAlignment.CENTER);
            tableHeader.setFillForegroundColor(IndexedColors.TAN.getIndex());
            tableHeader.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            applyBorder(tableHeader);

            this.tableCell = workbook.createCellStyle();
            tableCell.setWrapText(true);
            tableCell.setVerticalAlignment(VerticalAlignment.TOP);
            applyBorder(tableCell);

            this.tableCellRight = workbook.createCellStyle();
            tableCellRight.cloneStyleFrom(tableCell);
            tableCellRight.setAlignment(HorizontalAlignment.RIGHT);

            this.balanceLabel = workbook.createCellStyle();
            Font balanceFont = workbook.createFont();
            balanceFont.setBold(true);
            balanceLabel.setFont(balanceFont);

            this.balanceValue = workbook.createCellStyle();
        }

        private void applyBorder(CellStyle style) {
            style.setBorderTop(BorderStyle.THIN);
            style.setBorderRight(BorderStyle.THIN);
            style.setBorderBottom(BorderStyle.THIN);
            style.setBorderLeft(BorderStyle.THIN);
        }
    }
}
