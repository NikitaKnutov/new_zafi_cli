package kg.addtech.brokersclient.table.inputoutput;

import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.table.core.AbstractTable;
import kg.addtech.brokersclient.table.core.ActionButton;
import kg.addtech.brokersclient.table.core.Button;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Scope("prototype")
@Component
public class CryptoInputTable extends AbstractTable {

    private String url;

    @Override
    protected Class<?> getBaseClass() {
        return Input.class;
    }

    @Override
    protected String getUrl() {
        return this.url;
    }

    public CryptoInputTable setUrl(String url) {
        this.url = url;
        return this;
    }

    @Override
    protected String getTitle() {
        return "cryptoInput";
    }

    @Override
    protected void initColumns() {
        addColumn("id", true);
        addColumn("contractNumber", true);
        addColumn("client", true);
        addColumn("bill", true);
        addColumn("sum", true);
        addColumn("currency", true);
        addColumn("comment", true);
        addColumn("pdfLink", false);
    }

    @Override
    public CryptoInputTable setButtons(List<Button> buttons) {
        super.setButtons(buttons);
        return this;
    }

    public CryptoInputTable addDropDownButtons(List<ActionButton> actionButtons) {
        addDropDownButton("table.action-with-selected", "asd", Button.Color.Default,
                actionButtons
        );
        return this;
    }
}
