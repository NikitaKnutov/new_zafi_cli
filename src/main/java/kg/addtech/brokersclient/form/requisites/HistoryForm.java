package kg.addtech.brokersclient.form.requisites;

import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.entity.History;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.util.MoneyValue;
import kg.addtech.brokersclient.util.TimeHelper;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HistoryForm {

    String type;
    String createdBy;
    String createdAt;
    String sum;
    String currency;
    String exchangeRate;
    String commission;
    String authorizedWalletAddress;
    String actionView;
    String additionalId;

    public HistoryForm(History entity) {
        this.type = entity.getType().getTitle();
        this.createdBy = entity.getClient().getFullName();
        this.createdAt = entity.getCreatedAt().format(TimeHelper.DATE_TIME_FORMATTER);

        this.sum = MoneyValue.formatDisplay(entity.getSum());

        this.currency = entity.getCurrency() != null ? entity.getCurrency().getTitle() : "";

        // Получение курса из конвертации если доступно
        if (entity.getConversion() != null && entity.getConversion().getExchangeRate() != null) {
            this.exchangeRate = MoneyValue.formatDisplay(entity.getConversion().getExchangeRate());
        } else {
            this.exchangeRate = "";
        }
        this.commission = getConversionCommission(entity);

        this.actionView = entity.getType().getActionView();
        if (entity.getType().equals(ActionType.INPUT) || entity.getType().equals(ActionType.CRYPTO_INPUT)) {
            if (entity.getInput() != null) {
                actionView = actionView.concat(entity.getInput().getId().toString());
            }
        } else if (entity.getType().equals(ActionType.OUTPUT) || entity.getType().equals(ActionType.CRYPTO_OUTPUT)) {
            if (entity.getOutput() != null) {
                actionView = actionView.concat(entity.getOutput().getId().toString());
            }
        } else if (entity.getType().equals(ActionType.CONVERSION) || entity.getType().equals(ActionType.CRYPTO_CONVERSION)) {
            if (entity.getConversion() != null) {
                actionView = actionView.concat(entity.getConversion().getId().toString());
            }
        }

        if (entity.getType().equals(ActionType.CRYPTO_OUTPUT)
                && entity.getPurseRequisites() != null
                && entity.getPurseRequisites().getAddressCrypto() != null) {
            this.authorizedWalletAddress = entity.getPurseRequisites().getAddressCrypto();
        } else {
            this.authorizedWalletAddress = "";
        }
    }

    private String getConversionCommission(History entity) {
        Conversion conversion = entity.getConversion();
        if (conversion == null
                || entity.getConversionType() == null
                || conversion.getCommissionSource() == null
                || conversion.getCommissionSum() == null
                || conversion.getCommissionCurrency() == null
                || !entity.getConversionType().equals(conversion.getCommissionSource())) {
            return "";
        }
        return formatCommission(conversion.getCommissionSum())
                + " "
                + conversion.getCommissionCurrency().getTitle();
    }

    private String formatCommission(BigDecimal commissionSum) {
        String formatted = MoneyValue.formatDisplay(commissionSum);
        if (commissionSum.scale() > 0 && commissionSum.stripTrailingZeros().scale() <= 0) {
            return formatted + ".00";
        }
        return formatted;
    }
}
