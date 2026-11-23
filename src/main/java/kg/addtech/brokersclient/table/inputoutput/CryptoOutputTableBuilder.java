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
public class CryptoOutputTableBuilder {

    ObjectFactory<CryptoOutputTable> tableFactory;

    public CryptoOutputTable getTable(Employee employee, String uri) {
        CryptoOutputTable table = tableFactory
                .getObject();
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_ADMIN")) {
            list.addAll(List.of(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.confirm",
                            "/crypto/output/confirm",
                            true),
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.cancel",
                            "/crypto/output/cancel",
                            true)
            ));
        } else {
            table.addButton("action.create", "/crypto/output/create", Button.Color.primary, "plus2", "_self");
        }
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/crypto/output/view",
                        true));
        return table
                .setUrl("/api/crypto/output/table")
                .addDropDownButtons(list);
    }

    public CryptoOutputTable getTableCanceled(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/crypto/output/view",
                        true));
        return tableFactory
                .getObject()
                .addDropDownButtons(list)
                .setUrl("/api/crypto/output/table-canceled");
    }

    public CryptoOutputTable getTableConformed(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_CLIENT"))
            list.addAll(
                    List.of(
                            ActionButton.of(
                                    ActionButton.ActionButtonType.action,
                                    "action.clientConfirm",
                                    "/crypto/output/confirm-by-client",
                                    true),
                            ActionButton.of(
                                    ActionButton.ActionButtonType.action,
                                    "action.clientCancel",
                                    "/crypto/output/cancel-by-client",
                                    true)));

        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/crypto/output/view",
                        true));
        return tableFactory
                .getObject()
                .setUrl("/api/crypto/output/table-confirmed")
                .addDropDownButtons(list);
    }

    public CryptoOutputTable getTableExecuted(Employee employee, String uri) {
        List<ActionButton> list = new ArrayList<>();
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/crypto/output/view",
                        true));
        return tableFactory
                .getObject()
                .addDropDownButtons(list)
                .setUrl("/api/crypto/output/table-executed");
    }


    public CryptoOutputTable getTableConformedByClient(Employee employee, String s) {
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_ADMIN"))
            list.add(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.execute",
                            "/crypto/output/execute",
                            true));
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/crypto/output/view",
                        true));
        return tableFactory
                .getObject()
                .setUrl("/api/crypto/output/table-confirmed-by-client")
                .addDropDownButtons(list);
    }

    public CryptoOutputTable getTableCanceledByClient(Employee employee, String s) {
        List<ActionButton> list = new ArrayList<>();
        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/crypto/output/view",
                        true));
        return tableFactory
                .getObject()
                .addDropDownButtons(list)
                .setUrl("/api/crypto/output/table-canceled-by-client");
    }


}
