package kg.addtech.brokersclient.table.requisites;

import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.table.core.AbstractTable;
import kg.addtech.brokersclient.table.core.ActionButton;
import kg.addtech.brokersclient.table.core.Button;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class BankRequisitesTable extends AbstractTable {

    @Override
    protected Class<?> getBaseClass() {
        return BankRequisites.class;
    }

    @Override
    protected String getUrl() {
        return "/api/requisites/bank/table";
    }

    @Override
    protected String getTitle() {
        return "bankRequisites";
    }

    @Override
    protected void initButtons() {
        addButton("action.create", "/requisites/bank/create", Button.Color.primary, "plus2", "_self");
    }

    @Override
    protected void initColumns() {
        addColumn("currentAccount", true);
        addColumn("currency", true);
        addColumn("biq", true);
        addColumn("bankName", true);
        addColumn("swiftCode", true);
        addColumn("activityStatus", true);
        addColumn("comment", true);
    }


    public BankRequisitesTable addDropDownButtons(List<ActionButton> actionButtons) {
        addDropDownButton("table.action-with-selected", "asd", Button.Color.Default,
                actionButtons
        );
        return this;
    }


    public BankRequisitesTable build() {
        return this;
    }
}
