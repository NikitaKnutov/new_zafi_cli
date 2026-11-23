package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.enumerated.ConversionType;

import java.math.BigDecimal;

public record ConversionCommissionCalculation(
        BigDecimal resultSum,
        BigDecimal commissionSum,
        CommonReference commissionCurrency,
        ConversionType commissionSource
) {
}
