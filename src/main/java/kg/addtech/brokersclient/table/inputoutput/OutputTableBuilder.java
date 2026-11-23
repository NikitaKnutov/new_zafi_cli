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
public class OutputTableBuilder {

    ObjectFactory<OutputTable> tableFactory;

    public OutputTable getTable(Employee employee, String uri) {
        OutputTable table = tableFactory
                .getObject();
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_ADMIN")) {
            list.addAll(List.of(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.confirm",
                            "/output/confirm",
                            true),
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.cancel",
                            "/output/cancel",
                            true)
            ));
        } else {
            table.addButton("action.create", "/output/create", Button.Color.primary, "plus2", "_self");
        }
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/output/view",
                        false));
        return table
                .setUrl("/api/output/table")
                .addDropDownButtons(list);
    }

    public OutputTable getTableCanceled(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();

        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/output/view",
                        true));
        return tableFactory
                .getObject()
                .addDropDownButtons(list)
                .setUrl("/api/output/table-canceled");
    }

    public OutputTable getTableConformed(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_CLIENT"))
            list.addAll(List.of(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.clientConfirm",
                            "/output/confirm-by-client",
                            true),
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.clientCancel",
                            "/output/cancel-by-client",
                            true)));
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/output/view",
                        true));
        return tableFactory
                .getObject()
                .setUrl("/api/output/table-confirmed")
                .addDropDownButtons(list);
    }

    public OutputTable getTableExecuted(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();

        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/output/view",
                        true));
        return tableFactory
                .getObject()
                .addDropDownButtons(list)
                .setUrl("/api/output/table-executed");
    }


    public Object getTableConformedByClient(Employee employee, String s) {
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_ADMIN"))
            list.add(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.execute",
                            "/output/execute",
                            true));

        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/output/view",
                        true));
        return tableFactory
                .getObject()
                .setUrl("/api/output/table-confirmed-by-client")
                .addDropDownButtons(list);
    }

    public Object getTableCanceledByClient(Employee employee, String s) {
        List<ActionButton> list = new ArrayList<>();

        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/output/view",
                        true));
        return tableFactory
                .getObject()
                .addDropDownButtons(list)
                .setUrl("/api/output/table-canceled-by-client");
    }


}
