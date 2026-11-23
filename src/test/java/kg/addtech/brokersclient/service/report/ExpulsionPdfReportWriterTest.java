package kg.addtech.brokersclient.service.report;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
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
        row.setCommission("1.00 USDT");
        row.setAuthorizedWalletAddress("TX7AUeuMjbVwJK7fC3db72vmuPJ3SR3tBA");

        CommonReference som = new CommonReference();
        som.setTitle("СОМ");
        BankAccountForm bankBalance = new BankAccountForm();
        bankBalance.setCurrency(som);
        bankBalance.setSum("12,345");
        bankBalance.setAvailableSum("0");
        bankBalance.setBlockedSum("0");

        CommonReference usdt = new CommonReference();
        usdt.setTitle("USDT");
        BankAccountForm cryptoBalance = new BankAccountForm();
        cryptoBalance.setCurrency(usdt);
        cryptoBalance.setSum("67.89");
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

        String text = extractText(pdf);
        assertThat(text).contains(
                "ZAFIRAN",
                "ОсОО \"Мартэн Файнэнс\"",
                "72025PPVA000",
                "-452,745.13",
                "1.00 USDT",
                "Сальдо на конец периода",
                "Валюта: СОМ 12,345",
                "ВА: USDT 67.89"
        );
        assertThat(text).contains("TX7AUeuMjbVwJK7fC3db72vm", "uPJ3SR3tBA");
    }

    @Test
    void nullClientWritesAggregateTitleWithoutBrokerAccount() throws Exception {
        ExpulsionPdfReportWriter writer = new ExpulsionPdfReportWriter();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        HistoryForm row = new HistoryForm();
        row.setCreatedAt("22.04.2026 20:25");
        row.setType("Вывод");
        row.setSum("-100.00");
        row.setCurrency("USDT");
        row.setExchangeRate("");

        writer.write(
                outputStream,
                null,
                List.of(row),
                new CollectionForm<>(List.of()),
                new CollectionForm<>(List.of())
        );

        String text = extractText(outputStream.toByteArray());
        assertThat(text).contains("История операций");
        assertThat(text).doesNotContain("История операций:", "Брокерский счет:", "Сальдо на конец периода");
    }

    private String extractText(byte[] pdf) throws Exception {
        PdfReader reader = new PdfReader(pdf);
        try {
            StringBuilder text = new StringBuilder();
            for (int page = 1; page <= reader.getNumberOfPages(); page++) {
                text.append(PdfTextExtractor.getTextFromPage(reader, page)).append('\n');
            }
            return text.toString();
        } finally {
            reader.close();
        }
    }
}
