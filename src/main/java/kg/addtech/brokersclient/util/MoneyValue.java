package kg.addtech.brokersclient.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class MoneyValue {

    private MoneyValue() {
    }

    public static BigDecimal parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim()
                .replace("\u00A0", "")
                .replace("\u202F", "")
                .replace(" ", "");
        normalized = normalizeSeparators(normalized);
        return new BigDecimal(normalized);
    }

    private static String normalizeSeparators(String value) {
        int commaCount = value.length() - value.replace(",", "").length();
        if (!value.contains(".")) {
            return commaCount == 1 ? value.replace(",", ".") : value.replace(",", "");
        }

        value = value.replace(",", "");
        int decimalSeparatorIndex = value.lastIndexOf('.');
        if (decimalSeparatorIndex < 0) {
            return value;
        }
        String integerPart = value.substring(0, decimalSeparatorIndex)
                .replace(".", "");
        String fractionPart = value.substring(decimalSeparatorIndex + 1)
                .replace(".", "");
        return integerPart + "." + fractionPart;
    }

    public static String format(BigDecimal value) {
        return value == null ? null : value.toPlainString();
    }

    public static String formatDisplay(BigDecimal value) {
        if (value == null) {
            return null;
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat formatter = new DecimalFormat("#,##0.########", symbols);
        formatter.setMinimumFractionDigits(value.stripTrailingZeros().scale() > 0 ? 2 : 0);
        formatter.setMaximumFractionDigits(8);
        return formatter.format(value);
    }
}
