package kg.addtech.brokersclient.table.inputoutput;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.table.core.ActionButton;
import kg.addtech.brokersclient.table.core.Button;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Scope("prototype")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InputTableBuilder {

    ObjectFactory<InputTable> tableFactory;

    public InputTable getTable(Employee employee, String uri) {
        InputTable table = tableFactory
                .getObject();
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_ADMIN")) {
            list.addAll(List.of(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.confirm",
                            "/input/confirm",
                            true),
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.cancel",
                            "/input/cancel",
                            true)
            ));
        } else {
            table.addButton("action.create", "/input/create", Button.Color.primary, "plus2", "_self");
        }
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/input/view",
                        false));
        return table
                .setUrl("/api/input/table")
                .addDropDownButtons(list);
    }

    public InputTable getTableCanceled(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/input/view",
                        false));
        return tableFactory
                .getObject()
                .setUrl("/api/input/table-canceled")
                .addDropDownButtons(list);
    }

    public InputTable getTableConformed(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_ADMIN"))
            list.add(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.execute",
                            "/input/execute",
                            true));
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/input/view",
                        false));
        return tableFactory
                .getObject()
                .setUrl("/api/input/table-confirmed")
                .addDropDownButtons(list);
    }

    public InputTable getTableExecuted(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();

        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/input/view",
                        false));
        return tableFactory
                .getObject()
                .setUrl("/api/input/table-executed")
                .addDropDownButtons(list);
    }

}
