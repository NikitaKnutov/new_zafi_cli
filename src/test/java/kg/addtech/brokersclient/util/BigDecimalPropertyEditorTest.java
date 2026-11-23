package kg.addtech.brokersclient.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class BigDecimalPropertyEditorTest {

    @Test
    void parsesCommaDecimalSeparator() {
        BigDecimalPropertyEditor editor = new BigDecimalPropertyEditor();

        editor.setAsText("10000000,00");

        assertThat(editor.getValue()).isEqualTo(new BigDecimal("10000000.00"));
    }

    @Test
    void parsesDotDecimalSeparator() {
        BigDecimalPropertyEditor editor = new BigDecimalPropertyEditor();

        editor.setAsText("10000000.00");

        assertThat(editor.getValue()).isEqualTo(new BigDecimal("10000000.00"));
    }

    @Test
    void parsesBlankValueAsNull() {
        BigDecimalPropertyEditor editor = new BigDecimalPropertyEditor();

        editor.setAsText(" ");

        assertThat(editor.getValue()).isNull();
    }
}
