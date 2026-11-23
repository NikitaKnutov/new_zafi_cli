package kg.addtech.brokersclient.table.conversion;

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
public class ConversionTableBuilder {

    ObjectFactory<ConversionTable> tableFactory;

    public ConversionTable getTable(Employee employee, String status) {
        ConversionTable conversionTable = tableFactory.getObject();
        List<ActionButton> list = new ArrayList<>();
        if (status.equals("new") && employee.hasRole("ROLE_ADMIN")) {
            list.add(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.cancel",
                            "/conversion/cancel",
                            true));

            list.add(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.process",
                            String.join("/", "/conversion", "execute"),
                            false));
        }
        if (!status.equals("new") || !employee.hasRole("ROLE_ADMIN")) {
            list.add(
                    ActionButton.of(
                            ActionButton.ActionButtonType.action,
                            "action.view",
                            String.join("/", "/conversion", "view"),
                            false));
        }
        if (employee.hasRole("ROLE_ADMIN")) {
            conversionTable.addButton("action.conversionRequest", "/conversion", Button.Color.primary, "plus2", "_self");
        } else {
            conversionTable.addButton("action.conversionRequest", "/conversion/client", Button.Color.primary, "plus2", "_self");
        }
        return conversionTable
                .setUrl(status)
                .setTitle("conversionTable")
                .addDropDownButtons(list)
                .build();
    }


}
