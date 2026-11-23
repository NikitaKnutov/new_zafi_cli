package kg.addtech.brokersclient.entity.projection;

import java.math.BigDecimal;

/**
 * Projection для отображения комиссий брокера.
 */
public interface BrokerCommissionView {

    String getBankName();

    String getAddress();

    String getCurrencyTitle();

    BigDecimal getAmount();
}
