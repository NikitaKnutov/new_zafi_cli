package kg.addtech.brokersclient.controller.web;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class OutputAttachmentTemplateTest {

    @Test
    void outputCreate_shouldRenderAttachmentFileAsOptional() throws IOException {
        String content = Files.readString(Path.of("src/main/resources/templates/output/create.ftl"));

        assertThat(content).contains("<@form.fileInput \"attachmentForm.file\" false");
        assertThat(content).doesNotContain("<@form.fileInput \"attachmentForm.file\" true");
    }

    @Test
    void cryptoOutputCreate_shouldRenderAttachmentFileAsOptional() throws IOException {
        String content = Files.readString(Path.of("src/main/resources/templates/crypto/output/create.ftl"));

        assertThat(content).contains("<@form.fileInput \"attachmentForm.file\" false");
        assertThat(content).doesNotContain("<@form.fileInput \"attachmentForm.file\" true");
    }
}
