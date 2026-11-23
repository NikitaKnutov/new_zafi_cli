package kg.addtech.brokersclient.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyValueTest {

    @Test
    void parsesSingleCommaDecimalSeparator() {
        assertThat(MoneyValue.parse("10000000,25"))
                .isEqualByComparingTo(new BigDecimal("10000000.25"));
    }

    @Test
    void parsesDotDecimalSeparator() {
        assertThat(MoneyValue.parse("10000000.25"))
                .isEqualByComparingTo(new BigDecimal("10000000.25"));
    }

    @Test
    void parsesGroupedValueWithNonBreakingSpaces() {
        assertThat(MoneyValue.parse("1\u00A0234\u202F567,89"))
                .isEqualByComparingTo(new BigDecimal("1234567.89"));
    }

    @Test
    void parsesGroupedValueWithCommas() {
        assertThat(MoneyValue.parse("75,085,000"))
                .isEqualByComparingTo(new BigDecimal("75085000"));
    }

    @Test
    void parsesRightmostDotAsDecimalSeparatorAfterRemovingCommas() {
        assertThat(MoneyValue.parse("1.000.000,25"))
                .isEqualByComparingTo(new BigDecimal("1000.00025"));
    }

    @Test
    void parsesCommaGroupedValueWithDotDecimalSeparator() {
        assertThat(MoneyValue.parse("1,000,000.25"))
                .isEqualByComparingTo(new BigDecimal("1000000.25"));
    }

    @Test
    void parsesMixedGroupedValueWithDotDecimalSeparator() {
        assertThat(MoneyValue.parse("1,000.000.25"))
                .isEqualByComparingTo(new BigDecimal("1000000.25"));
    }

    @Test
    void parsesRightmostDotAsDecimalSeparatorWhenCommasFollowIt() {
        assertThat(MoneyValue.parse("1.000,000,25"))
                .isEqualByComparingTo(new BigDecimal("1.00000025"));
    }

    @Test
    void parsesBlankAsNull() {
        assertThat(MoneyValue.parse(" ")).isNull();
    }

    @Test
    void formatsWithoutScientificNotation() {
        assertThat(MoneyValue.format(new BigDecimal("0.00000001")))
                .isEqualTo("0.00000001");
    }

    @Test
    void formatsDisplayWithCommaGroupingAndDotDecimalSeparator() {
        assertThat(MoneyValue.formatDisplay(new BigDecimal("1000000.25")))
                .isEqualTo("1,000,000.25");
    }

    @Test
    void formatsDisplayWithoutDecimalPartForWholeNumbers() {
        assertThat(MoneyValue.formatDisplay(new BigDecimal("1000000.00")))
                .isEqualTo("1,000,000");
    }

    @Test
    void formatsDisplayWithTwoDecimalDigitsWhenNeeded() {
        assertThat(MoneyValue.formatDisplay(new BigDecimal("1000000.10")))
                .isEqualTo("1,000,000.10");
    }

    @Test
    void formatsDisplayWithUpToEightDecimalDigits() {
        assertThat(MoneyValue.formatDisplay(new BigDecimal("1000000.12345678")))
                .isEqualTo("1,000,000.12345678");
    }
}
