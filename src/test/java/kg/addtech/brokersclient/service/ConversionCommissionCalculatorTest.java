package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.enumerated.ConversionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConversionCommissionCalculatorTest {

    private final ConversionCommissionCalculator calculator = new ConversionCommissionCalculator();
    private final CommonReference kgs = currency("KGS");
    private final CommonReference usd = currency("USD");
    private final CommonReference usdt = currency("USDT");

    @Test
    void fiatToCryptoDeductsCommissionFromSourceFiatBeforeExchange() {
        ConversionCommissionCalculation result = calculator.calculate(
                kgs, usdt,
                new BigDecimal("1000.00"),
                new BigDecimal("2.00000000"),
                false, true, false, null);

        assertThat(result.commissionSum()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.commissionCurrency()).isSameAs(kgs);
        assertThat(result.commissionSource()).isEqualTo(ConversionType.CURRENT);
        assertThat(result.resultSum()).isEqualTo(new BigDecimal("2000.00000000"));
    }

    @Test
    void cryptoToFiatDeductsCommissionFromTargetFiatAfterExchange() {
        ConversionCommissionCalculation result = calculator.calculate(
                usdt, kgs,
                new BigDecimal("2.00000000"),
                new BigDecimal("500.00000000"),
                true, false, false, ConversionType.CURRENT);

        assertThat(result.commissionSum()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.commissionCurrency()).isSameAs(kgs);
        assertThat(result.commissionSource()).isEqualTo(ConversionType.TARGET);
        assertThat(result.resultSum()).isEqualTo(new BigDecimal("1000.00"));
    }

    @Test
    void fiatToFiatCanDeductCommissionFromSourceSide() {
        ConversionCommissionCalculation result = calculator.calculate(
                kgs, usd,
                new BigDecimal("1000.00"),
                new BigDecimal("0.50000000"),
                false, false, false, ConversionType.CURRENT);

        assertThat(result.commissionSum()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.commissionCurrency()).isSameAs(kgs);
        assertThat(result.commissionSource()).isEqualTo(ConversionType.CURRENT);
        assertThat(result.resultSum()).isEqualTo(new BigDecimal("500.00"));
    }

    @Test
    void fiatToFiatCanDeductCommissionFromTargetSide() {
        ConversionCommissionCalculation result = calculator.calculate(
                kgs, usd,
                new BigDecimal("1000.00"),
                new BigDecimal("0.50000000"),
                false, false, false, ConversionType.TARGET);

        assertThat(result.commissionSum()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.commissionCurrency()).isSameAs(usd);
        assertThat(result.commissionSource()).isEqualTo(ConversionType.TARGET);
        assertThat(result.resultSum()).isEqualTo(new BigDecimal("500.00"));
    }

    @Test
    void reverseExchangeRateUsesDivisionWithoutChangingCommissionSide() {
        ConversionCommissionCalculation result = calculator.calculate(
                kgs, usdt,
                new BigDecimal("1000.00"),
                new BigDecimal("4.00000000"),
                false, true, true, null);

        assertThat(result.commissionSum()).isEqualTo(new BigDecimal("0.00"));
        assertThat(result.commissionSource()).isEqualTo(ConversionType.CURRENT);
        assertThat(result.resultSum()).isEqualTo(new BigDecimal("250.00000000"));
    }

    @Test
    void cryptoToCryptoIsRejected() {
        assertThatThrownBy(() -> calculator.calculate(
                usdt, usdt,
                new BigDecimal("1.00000000"),
                new BigDecimal("1.00000000"),
                true, true, false, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Crypto to crypto conversion is not supported");
    }

    @Test
    void fiatToFiatRequiresCommissionSource() {
        assertThatThrownBy(() -> calculator.calculate(
                kgs, usd,
                new BigDecimal("1000.00"),
                new BigDecimal("0.50000000"),
                false, false, false, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("commissionSource is required for fiat to fiat");
    }

    @Test
    void currentCommissionCurrencyIsRequiredWhenCommissionComesFromCurrentSide() {
        assertThatThrownBy(() -> calculator.calculate(
                null, usdt,
                new BigDecimal("1000.00"),
                new BigDecimal("2.00000000"),
                false, true, false, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("currentCurrency is required for current-side commission");
    }

    @Test
    void targetCommissionCurrencyIsRequiredWhenCommissionComesFromTargetSide() {
        assertThatThrownBy(() -> calculator.calculate(
                usdt, null,
                new BigDecimal("2.00000000"),
                new BigDecimal("500.00000000"),
                true, false, false, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("targetCurrency is required for target-side commission");
    }

    private CommonReference currency(String code) {
        CommonReference reference = new CommonReference();
        reference.setCode(code);
        reference.setTitle(code);
        return reference;
    }
}
