package kg.addtech.brokersclient.service.report;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.form.BankAccountForm;
import kg.addtech.brokersclient.form.CollectionForm;
import kg.addtech.brokersclient.form.requisites.HistoryForm;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExpulsionExcelReportWriterTest {

    @Test
    void writesBrandedExcelReportWithHistoryAndBalances() throws Exception {
        ExpulsionExcelReportWriter writer = new ExpulsionExcelReportWriter();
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
        row.setCommission("1.00 USDT");
        row.setAuthorizedWalletAddress("TX7AUeuMjbVwJK7fC3db72vmuPJ3SR3tBA");

        CommonReference som = new CommonReference();
        som.setTitle("СОМ");
        BankAccountForm bankBalance = new BankAccountForm();
        bankBalance.setCurrency(som);
        bankBalance.setSum("12,345");

        CommonReference usdt = new CommonReference();
        usdt.setTitle("USDT");
        BankAccountForm cryptoBalance = new BankAccountForm();
        cryptoBalance.setCurrency(usdt);
        cryptoBalance.setSum("67.89");

        writer.write(
                outputStream,
                client,
                List.of(row),
                new CollectionForm<>(List.of(bankBalance)),
                new CollectionForm<>(List.of(cryptoBalance))
        );

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(outputStream.toByteArray()))) {
            XSSFSheet sheet = workbook.getSheet("История операций");

            assertThat(sheet).isNotNull();
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("ZAFIRAN");
            assertThat(sheet.getRow(6).getCell(0).getStringCellValue())
                    .isEqualTo("История операций: ОсОО \"Мартэн Файнэнс\"");
            assertThat(sheet.getRow(7).getCell(0).getStringCellValue()).isEqualTo("Брокерский счет: 72025PPVA000");

            assertThat(sheet.getRow(9).getCell(0).getStringCellValue()).isEqualTo("Дата операции");
            assertThat(sheet.getRow(9).getCell(5).getStringCellValue())
                    .isEqualTo("Комиссия");
            assertThat(sheet.getRow(9).getCell(6).getStringCellValue())
                    .isEqualTo("Адрес авторизованного кошелька клиента");
            assertThat(sheet.getRow(10).getCell(1).getStringCellValue()).isEqualTo("Вывод - Крипто");
            assertThat(sheet.getRow(10).getCell(5).getStringCellValue())
                    .isEqualTo("1.00 USDT");
            assertThat(sheet.getRow(10).getCell(6).getStringCellValue())
                    .isEqualTo("TX7AUeuMjbVwJK7fC3db72vmuPJ3SR3tBA");

            assertThat(sheet.getRow(12).getCell(0).getStringCellValue()).isEqualTo("Сальдо на конец периода");
            assertThat(sheet.getRow(13).getCell(0).getStringCellValue()).isEqualTo("Валюта: СОМ");
            assertThat(sheet.getRow(13).getCell(1).getStringCellValue()).isEqualTo("12,345");
            assertThat(sheet.getRow(14).getCell(0).getStringCellValue()).isEqualTo("ВА: USDT");
            assertThat(sheet.getRow(14).getCell(1).getStringCellValue()).isEqualTo("67.89");
        }
    }

    @Test
    void nullClientWritesAggregateTitleWithoutBrokerAccount() throws Exception {
        ExpulsionExcelReportWriter writer = new ExpulsionExcelReportWriter();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        writer.write(
                outputStream,
                null,
                List.of(),
                new CollectionForm<>(List.of()),
                new CollectionForm<>(List.of())
        );

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(outputStream.toByteArray()))) {
            XSSFSheet sheet = workbook.getSheet("История операций");

            assertThat(sheet.getRow(6).getCell(0).getStringCellValue()).isEqualTo("История операций");
            assertThat((Object) sheet.getRow(7)).isNull();
            assertThat((Object) sheet.getRow(10)).isNull();
        }
    }
}
