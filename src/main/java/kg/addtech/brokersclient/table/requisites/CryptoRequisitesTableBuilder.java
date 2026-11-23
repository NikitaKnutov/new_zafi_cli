package kg.addtech.brokersclient.table.requisites;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.table.core.ActionButton;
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
public class CryptoRequisitesTableBuilder {

    ObjectFactory<CryptoRequisitesTable> tableFactory;


    public CryptoRequisitesTable getTable(Employee employee) {
        CryptoRequisitesTable table = tableFactory
                .getObject();
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_ADMIN")) {
            list.add(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.exchange",
                            "/conversion/crypto",
                            false
                    )
            );
        }

        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.edit",
                        "/requisites/crypto/edit",
                        false
                )
        );

        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/requisites/crypto/view",
                        false
                )
        );
        return table
                .addDropDownButtons(list);
    }
}
