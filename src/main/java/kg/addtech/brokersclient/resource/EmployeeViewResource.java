package kg.addtech.brokersclient.resource;

import kg.addtech.brokersclient.entity.Employee;
import lombok.Data;

import java.util.Objects;

@Data
public class EmployeeViewResource {

    private String id;

    private String email;

    private String phone;

    private String physical;

    private String fullName;

    private String status;

    private String anketa;

    public EmployeeViewResource(Employee employee) {
        this.id = employee.getSelectorId();
        this.email = employee.getEmail();
        this.phone = employee.getPhone();
        if (employee.isPhysical()) {
            this.physical = "Физическое лицо";
        } else {
            this.physical = "Юридическое лицо";
        }
        this.fullName = employee.getFullName();
        this.status = employee.getStatus().getSelectorTitle();
        if (Objects.nonNull(employee.getAnketa())) {
            this.anketa = "/api/attachment/".concat(employee.getAnketa().getUid());
        }
    }
}
