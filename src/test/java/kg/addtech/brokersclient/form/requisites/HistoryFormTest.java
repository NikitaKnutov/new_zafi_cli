package kg.addtech.brokersclient.form.requisites;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.entity.History;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.enumerated.ConversionType;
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

    @Test
    void conversionChargedSideShowsCommission() {
        History history = baseHistory(ActionType.CONVERSION);
        history.setConversionType(ConversionType.CURRENT);
        history.setConversion(conversion(
                ConversionType.CURRENT,
                new BigDecimal("1.00"),
                "USDT"
        ));

        HistoryForm form = new HistoryForm(history);

        assertThat(form.getCommission()).isEqualTo("1.00 USDT");
    }

    @Test
    void conversionOppositeSideLeavesCommissionBlank() {
        History history = baseHistory(ActionType.CONVERSION);
        history.setConversionType(ConversionType.TARGET);
        history.setConversion(conversion(
                ConversionType.CURRENT,
                new BigDecimal("1.00"),
                "USDT"
        ));

        HistoryForm form = new HistoryForm(history);

        assertThat(form.getCommission()).isEmpty();
    }

    @Test
    void conversionWithMissingCommissionDataLeavesCommissionBlank() {
        History history = baseHistory(ActionType.CONVERSION);
        history.setConversionType(ConversionType.CURRENT);
        history.setConversion(conversion(
                ConversionType.CURRENT,
                null,
                "USDT"
        ));

        HistoryForm form = new HistoryForm(history);

        assertThat(form.getCommission()).isEmpty();
    }

    private Conversion conversion(ConversionType commissionSource, BigDecimal commissionSum, String commissionCurrency) {
        CommonReference currency = new CommonReference();
        currency.setTitle(commissionCurrency);
        Conversion conversion = Conversion.builder()
                .commissionSource(commissionSource)
                .commissionSum(commissionSum)
                .commissionCurrency(currency)
                .build();
        ReflectionTestUtils.setField(conversion, "id", 1L);
        return conversion;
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
