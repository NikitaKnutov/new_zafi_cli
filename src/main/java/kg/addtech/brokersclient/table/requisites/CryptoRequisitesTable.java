package kg.addtech.brokersclient.table.requisites;

import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.table.core.AbstractTable;
import kg.addtech.brokersclient.table.core.ActionButton;
import kg.addtech.brokersclient.table.core.Button;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class CryptoRequisitesTable extends AbstractTable {


    @Override
    protected Class<?> getBaseClass() {
        return CryptoRequisites.class;
    }

    @Override
    protected String getUrl() {
        return "/api/requisites/crypto/table";
    }

    @Override
    protected String getTitle() {
        return "cryptoRequisites";
    }

    @Override
    protected void initButtons() {
        addButton("action.create", "/requisites/crypto/create", Button.Color.primary, "plus2", "_self");
    }

    @Override
    protected void initColumns() {
        addColumn("addressCrypto", true);
        addColumn("network", true);
        addColumn("cryptoType", true);
        addColumn("comment", true);
        addColumn("currency", true);
    }

    public CryptoRequisitesTable addDropDownButtons(List<ActionButton> actionButtons) {
        addDropDownButton("table.action-with-selected", "asd", Button.Color.Default,
                actionButtons
        );
        return this;
    }

    public CryptoRequisitesTable build() {
        return this;
    }
}
