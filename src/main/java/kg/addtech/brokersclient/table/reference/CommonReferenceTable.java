package kg.addtech.brokersclient.table.reference;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.table.core.AbstractTable;
import kg.addtech.brokersclient.table.core.ActionButton;
import kg.addtech.brokersclient.table.core.Button;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CommonReferenceTable extends AbstractTable {
    private static final long serialVersionUID = 9057742360512974188L;

    @Override
    protected Class<?> getBaseClass() {
        return CommonReference.class;
    }

    @Override
    protected String getUrl() {
        return "/api/common-reference/table";
    }

    @Override
    protected String getTitle() {
        return "commonReference.table";
    }

    @Override
    protected void initFilters() {
        addFilterSelect("type", "/reference/common-reference-type");
    }

    @Override
    protected void initColumns() {
        addColumn("id", true);
        addColumn("type", true);
        addColumn("code", true);
        addColumn("title", true);
        addColumn("status", true);
    }

    @Override
    protected void initDropDownButtons() {
        addDropDownButton("table.action-with-selected", "asd", Button.Color.Default,
                List.of(

                        ActionButton.of(
                                ActionButton.ActionButtonType.action,
                                "action.edit",
                                "/common-reference/edit",
                                false
                        )
                )
        );
    }

    @Override
    protected void initButtons() {
        addButton("action.create", "/common-reference/create", Button.Color.primary, "plus2", "_self");
    }

}