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
public class CryptoInputTableBuilder {

    ObjectFactory<CryptoInputTable> tableFactory;

    public CryptoInputTable getTable(Employee employee, String uri) {
        CryptoInputTable table = tableFactory
                .getObject();
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_ADMIN")) {
            list.addAll(List.of(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.confirm",
                            "/crypto/input/confirm",
                            true),
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.cancel",
                            "/crypto/input/cancel",
                            true)
            ));
        } else {
            table.addButton("action.create", "/crypto/input/create", Button.Color.primary, "plus2", "_self");
        }
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/crypto/input/view",
                        false));
        return table
                .setUrl("/api/crypto/input/table")
                .addDropDownButtons(list);
    }

    public CryptoInputTable getTableCanceled(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();

        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/crypto/input/view",
                        false));
        return tableFactory
                .getObject()
                .addDropDownButtons(list)
                .setUrl("/api/crypto/input/table-canceled");
    }

    public CryptoInputTable getTableConformed(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_ADMIN"))
            list.add(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.execute",
                            "/crypto/input/execute",
                            true));
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/crypto/input/view",
                        false));
        return tableFactory
                .getObject()
                .setUrl("/api/crypto/input/table-confirmed")
                .addDropDownButtons(list);
    }

    public CryptoInputTable getTableExecuted(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/crypto/input/view",
                        false));
        return tableFactory
                .getObject()
                .addDropDownButtons(list)
                .setUrl("/api/crypto/input/table-executed");
    }

}
