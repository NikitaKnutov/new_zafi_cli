package kg.addtech.brokersclient.util;

import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class PdfUtil {

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private static final Font VALUE_FONT = FontFactory.getFont(FontFactory.HELVETICA, 11);

    public static byte[] createRequestPdf(String title,
                                          String requestType,
                                          String clientName,
                                          String contractNumber,
                                          String bill,
                                          Map<String, String> fields,
                                          String comment) {
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(document, outputStream);
            document.open();

            Paragraph header = new Paragraph(title, TITLE_FONT);
            header.setAlignment(Element.ALIGN_LEFT);
            document.add(header);
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Дата: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")), VALUE_FONT));
            document.add(new Paragraph("Клиент: " + nullToEmpty(clientName), VALUE_FONT));
            document.add(new Paragraph("Тип заявки: " + nullToEmpty(requestType), VALUE_FONT));
            document.add(new Paragraph("Договор №: " + nullToEmpty(contractNumber), VALUE_FONT));
            document.add(new Paragraph("Счет / Реквизиты: " + nullToEmpty(bill), VALUE_FONT));
            document.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(2);
            table.setWidths(new float[]{2, 5});
            table.setWidthPercentage(100);
            table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
            table.getDefaultCell().setPadding(5);

            if (fields == null) {
                fields = new LinkedHashMap<>();
            }
            for (Map.Entry<String, String> entry : fields.entrySet()) {
                table.addCell(createCell(entry.getKey(), HEADER_FONT));
                table.addCell(createCell(nullToEmpty(entry.getValue()), VALUE_FONT));
            }

            document.add(table);

            if (comment != null && !comment.isBlank()) {
                document.add(Chunk.NEWLINE);
                Paragraph commentHeader = new Paragraph("Комментарий:", HEADER_FONT);
                document.add(commentHeader);
                document.add(new Paragraph(comment, VALUE_FONT));
            }

            document.close();
            return outputStream.toByteArray();
        } catch (DocumentException e) {
            throw new RuntimeException("Не удалось создать PDF файл", e);
        }
    }

    private static PdfPCell createCell(String content, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(nullToEmpty(content), font));
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.setPadding(4);
        return cell;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
