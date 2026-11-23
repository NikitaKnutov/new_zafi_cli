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
import java.util.Optional;

@Component
@Scope("prototype")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BankRequisitesTableBuilder {

    ObjectFactory<BankRequisitesTable> tableFactory;


    public BankRequisitesTable getTable(Employee employee) {
        BankRequisitesTable table = tableFactory
                .getObject();
        List<ActionButton> list = new ArrayList<>();
        if (employee.getRole().getCode().equals("ROLE_ADMIN")) {
            list.add(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.exchange",
                            "/conversion/bank",
                            false
                    )
            );
        }

        Optional.ofNullable(list).orElse(new ArrayList<>()).add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.edit",
                        "/requisites/bank/edit",
                        false
                )
        );

        list.add(
                ActionButton.of(
                        ActionButton.ActionButtonType.action,
                        "action.view",
                        "/requisites/bank/view",
                        false
                )
        );

        return table
                .addDropDownButtons(list);
    }
}
