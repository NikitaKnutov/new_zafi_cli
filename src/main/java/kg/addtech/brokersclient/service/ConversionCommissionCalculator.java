package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.enumerated.ConversionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class ConversionCommissionCalculator {

    private static final BigDecimal COMMISSION_RATE = BigDecimal.ZERO;
    private static final int FIAT_SCALE = 2;
    private static final int CRYPTO_SCALE = 8;
    private static final int DIVISION_SCALE = 16;

    public ConversionCommissionCalculation calculate(
            CommonReference currentCurrency,
            CommonReference targetCurrency,
            BigDecimal sourceAmount,
            BigDecimal rate,
            boolean currentIsCrypto,
            boolean targetIsCrypto,
            boolean reverseExchangeRate,
            ConversionType requestedCommissionSource) {

        requirePositive(sourceAmount, "sourceAmount");
        requirePositive(rate, "exchangeRate");
        requireCurrency(currentCurrency, "currentCurrency is required for current-side commission");
        requireCurrency(targetCurrency, "targetCurrency is required for target-side commission");

        if (currentIsCrypto && targetIsCrypto) {
            throw new IllegalArgumentException("Crypto to crypto conversion is not supported");
        }

        ConversionType commissionSource = normalizeCommissionSource(
                currentIsCrypto,
                targetIsCrypto,
                requestedCommissionSource);

        if (!currentIsCrypto && targetIsCrypto) {
            BigDecimal fee = fiatFee(sourceAmount);
            BigDecimal netSource = sourceAmount.subtract(fee);
            BigDecimal result = exchange(netSource, rate, reverseExchangeRate)
                    .setScale(CRYPTO_SCALE, RoundingMode.HALF_UP);
            return new ConversionCommissionCalculation(result, fee, currentCurrency, ConversionType.CURRENT);
        }

        if (currentIsCrypto) {
            BigDecimal grossTarget = exchange(sourceAmount, rate, reverseExchangeRate);
            BigDecimal fee = fiatFee(grossTarget);
            BigDecimal result = grossTarget.subtract(fee).setScale(FIAT_SCALE, RoundingMode.HALF_UP);
            return new ConversionCommissionCalculation(result, fee, targetCurrency, ConversionType.TARGET);
        }

        if (commissionSource == ConversionType.CURRENT) {
            BigDecimal fee = fiatFee(sourceAmount);
            BigDecimal netSource = sourceAmount.subtract(fee);
            BigDecimal result = exchange(netSource, rate, reverseExchangeRate)
                    .setScale(FIAT_SCALE, RoundingMode.HALF_UP);
            return new ConversionCommissionCalculation(result, fee, currentCurrency, ConversionType.CURRENT);
        }

        BigDecimal grossTarget = exchange(sourceAmount, rate, reverseExchangeRate);
        BigDecimal fee = fiatFee(grossTarget);
        BigDecimal result = grossTarget.subtract(fee).setScale(FIAT_SCALE, RoundingMode.HALF_UP);
        return new ConversionCommissionCalculation(result, fee, targetCurrency, ConversionType.TARGET);
    }

    public ConversionType normalizeCommissionSource(
            boolean currentIsCrypto,
            boolean targetIsCrypto,
            ConversionType requestedCommissionSource) {

        if (!currentIsCrypto && targetIsCrypto) {
            return ConversionType.CURRENT;
        }
        if (currentIsCrypto && !targetIsCrypto) {
            return ConversionType.TARGET;
        }
        if (!currentIsCrypto) {
            if (requestedCommissionSource == null) {
                throw new IllegalArgumentException("commissionSource is required for fiat to fiat");
            }
            return requestedCommissionSource;
        }
        throw new IllegalArgumentException("Crypto to crypto conversion is not supported");
    }

    private BigDecimal exchange(BigDecimal amount, BigDecimal rate, boolean reverseExchangeRate) {
        if (reverseExchangeRate) {
            return amount.divide(rate, DIVISION_SCALE, RoundingMode.HALF_UP);
        }
        return amount.multiply(rate);
    }

    private BigDecimal fiatFee(BigDecimal amount) {
        return amount.multiply(COMMISSION_RATE)
                .setScale(FIAT_SCALE, RoundingMode.HALF_UP);
    }

    private void requirePositive(BigDecimal value, String label) {
        if (value == null || value.signum() <= 0) {
            throw new IllegalArgumentException(label + " must be positive");
        }
    }

    private void requireCurrency(CommonReference value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
    }
}
