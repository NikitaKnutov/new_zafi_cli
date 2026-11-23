package kg.addtech.brokersclient.table.employee;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.table.core.AbstractTable;
import kg.addtech.brokersclient.table.core.Button;
import kg.addtech.brokersclient.table.core.filter.TextFilter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmployeeTable extends AbstractTable {

    @Override
    protected Class<?> getBaseClass() {
        return Employee.class;
    }

    @Override
    protected String getUrl() {
        return "/api/employee/table";
    }

    @Override
    protected String getTitle() {
        return "employee";
    }

    @Override
    protected void initButtons() {
        addButton("action.create", "/employee/create", Button.Color.primary, "user-plus", "_self");
    }

    @Override
    protected void initColumns() {
        addColumn("fullName", true);
        addColumn("emailAndPhone", true);
        addColumn("physicalOrJur", true);
        addColumn("status", true);
    }

    @Override
    protected void initFilters() {
        setFilters(
                List.of(
                        new TextFilter().setName("email").setTitle("employee.email"),
                        new TextFilter().setName("phone").setTitle("employee.phone"),
                        new TextFilter().setName("fullName").setTitle("employee.fullName")
                )
        );
    }

    public EmployeeTable build() {
        return this;
    }

}