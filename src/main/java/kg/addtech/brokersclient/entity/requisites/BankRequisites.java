package kg.addtech.brokersclient.entity.requisites;

import kg.addtech.brokersclient.component.Selectable;
import kg.addtech.brokersclient.entity.base.AuditedEntity;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.NotAudited;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

@Entity
@Setter
@Getter
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BankRequisites extends AuditedEntity implements Selectable {

    @NotNull
    @Size(max = 255)
    @Column(length = 255)
    String currentAccount;

    @NotAudited
    @ManyToMany
    @JoinTable(name = "m2m_bank_currency",
            joinColumns = {@JoinColumn(name = "bank_id")},
            inverseJoinColumns = {@JoinColumn(name = "currency_id")})
    Set<CommonReference> currency;

    @NotNull
    Long biq;

    @NotEmpty
    String bankName;

    @NotEmpty
    String swiftCode;

    @NotEmpty
    String country;

    @NotEmpty
    String city;

    @NotEmpty
    String street;

    String postCode;

    @NotEmpty
    String building;

    @NotEmpty
    String office;


    @NotNull
    Boolean status;

    String comment;

    @Override
    public String getSelectorId() {
        return this.getId().toString();
    }

    @Override
    public String getSelectorTitle() {
        return this.bankName;
    }
}
