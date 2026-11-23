package kg.addtech.brokersclient.util;

import java.beans.PropertyEditorSupport;
public class BigDecimalPropertyEditor extends PropertyEditorSupport {

    @Override
    public void setAsText(String text) {
        if (text == null || text.isBlank()) {
            setValue(null);
            return;
        }

        setValue(MoneyValue.parse(text));
    }
}
