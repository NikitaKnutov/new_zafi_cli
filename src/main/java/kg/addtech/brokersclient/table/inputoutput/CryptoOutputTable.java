package kg.addtech.brokersclient.table.inputoutput;

import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.table.core.AbstractTable;
import kg.addtech.brokersclient.table.core.ActionButton;
import kg.addtech.brokersclient.table.core.Button;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class CryptoOutputTable extends AbstractTable {
    @Override
    protected Class<?> getBaseClass() {
        return Output.class;
    }

    private String url;

    @Override
    protected String getUrl() {
        return this.url;
    }


    @Override
    protected String getTitle() {
        return "cryptoOutput";
    }

    public CryptoOutputTable setUrl(String url) {
        this.url = url;
        return this;
    }


    @Override
    protected void initColumns() {
        addColumn("contractNumber", true);
        addColumn("client", true);
        addColumn("bill", true);
        addColumn("sum", true);
        addColumn("currency", true);
        addColumn("comment", true);
        addColumn("brokerageCommission", true);
        addColumn("totalSum", true);
        addColumn("pdfLink", false);
    }

    @Override
    public CryptoOutputTable setButtons(List<Button> buttons) {
        super.setButtons(buttons);
        return this;
    }


    public CryptoOutputTable addDropDownButtons(List<ActionButton> actionButtons) {
        addDropDownButton("table.action-with-selected", "asd", Button.Color.Default,
                actionButtons
        );
        return this;
    }
}
