package kg.addtech.brokersclient.table.conversion;

import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.table.core.AbstractTable;
import kg.addtech.brokersclient.table.core.ActionButton;
import kg.addtech.brokersclient.table.core.Button;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConversionTable extends AbstractTable {

    String url;
    String title = "conversionTable";

    @Override
    protected Class<?> getBaseClass() {
        return Conversion.class;
    }

    @Override
    protected String getUrl() {
        return url;
    }

    public ConversionTable setUrl(String status) {
        this.url = String.join("/", "/api/conversion", status);
        return this;
    }

    @Override
    protected String getTitle() {
        return title;
    }


    protected ConversionTable setTitle(String title) {
        this.title = title;
        return this;
    }


    @Override
    protected void initColumns() {
        addColumn("createdAt", false);
        addColumn("createdBy", false);
        addColumn("currentCurrency", true);
        addColumn("targetCurrency", true);
        addColumn("sum", true);
        addColumn("exchangeRate", true);
        addColumn("resultSum", true);
    }


    public ConversionTable build() {
        return this;
    }

    public ConversionTable addDropDownButtons(List<ActionButton> actionButtons) {
        addDropDownButton("table.action-with-selected", "asd", Button.Color.Default,
                actionButtons
        );
        return this;
    }

}
