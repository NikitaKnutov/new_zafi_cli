package kg.addtech.brokersclient.table.conversion;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.table.core.ActionButton;
import kg.addtech.brokersclient.table.core.Button;
import kg.addtech.brokersclient.table.core.DropDownButton;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ConversionTableBuilderTest {

    private final ConversionTableBuilder builder = new ConversionTableBuilder(ConversionTable::new);

    @Test
    void getTable_shouldShowViewActionForClientNewConversions() {
        ConversionTable table = builder.getTable(employeeWithRole("ROLE_CLIENT"), "new");

        List<ActionButton> buttons = firstDropdownButtons(table);
        assertThat(buttons).hasSize(1);
        assertThat(rawTitle(buttons.get(0))).isEqualTo("action.view");
        assertThat(buttons.get(0).getActionUrl()).isEqualTo("/conversion/view");
    }

    @Test
    void getTable_shouldKeepAdminProcessingActionsForNewConversions() {
        ConversionTable table = builder.getTable(employeeWithRole("ROLE_ADMIN"), "new");

        List<ActionButton> buttons = firstDropdownButtons(table);
        assertThat(buttons).extracting(this::rawTitle)
                .containsExactly("action.cancel", "action.process");
    }

    private String rawTitle(ActionButton button) {
        try {
            Field title = Button.class.getDeclaredField("title");
            title.setAccessible(true);
            return (String) title.get(button);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to read action button title", e);
        }
    }

    private List<ActionButton> firstDropdownButtons(ConversionTable table) {
        List<DropDownButton> dropDownButtons = table.getDropDownButtons();
        assertThat(dropDownButtons).hasSize(1);
        return dropDownButtons.get(0).getButtons();
    }

    private Employee employeeWithRole(String code) {
        SecurityRole role = new SecurityRole();
        role.setCode(code);
        Employee employee = new Employee();
        employee.setRole(role);
        return employee;
    }
}
