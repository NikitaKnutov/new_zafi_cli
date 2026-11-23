package kg.addtech.brokersclient.form.employee;

import kg.addtech.brokersclient.entity.Attachment;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.form.AttachmentForm;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Map;

@Data
@NoArgsConstructor
public class EmployeeForm {

    private Long id;

    @NotEmpty
    @Size(max = 50)
    private String email;

    @NotEmpty
    @Size(max = 50)
    private String phone;

    @NotEmpty
    private String password;

    @NotEmpty
    @Size(min = 3)
    private String confirmPassword;

    private boolean physical = true;

    private Map<String, String> radioValues = Map.of(
            "true", "Физическое лицо",
            "false", "Юридическое лицо");

    @NotEmpty
    @Size(max = 50)
    private String fullName;

    @NotEmpty
    @Size(max = 50)
    private String contractNumber;

    @NotEmpty
    @Size(max = 50)
    private String personalAccountNumber;

    private CommonReference status;

    private Attachment anketa;

    private AttachmentForm anketaForm;

    private boolean enabled;

    public EmployeeForm(Employee employee) {
        this.id = employee.getId();
        this.enabled = employee.isEnabled();
        this.email = employee.getEmail();
        this.phone = employee.getPhone();
        this.password = employee.getPassword();
        this.physical = employee.isPhysical();
        this.fullName = employee.getFullName();
        this.contractNumber = employee.getContractNumber();
        this.personalAccountNumber = employee.getPersonalAccountNumber();
        this.status = employee.getStatus();
        this.anketa = employee.getAnketa();
    }
}
