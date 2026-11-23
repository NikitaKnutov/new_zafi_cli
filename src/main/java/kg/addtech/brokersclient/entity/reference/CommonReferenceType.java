package kg.addtech.brokersclient.entity.reference;

import kg.addtech.brokersclient.component.Selectable;
import kg.addtech.brokersclient.entity.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
@Entity
@Table(name = "ref_common_reference_type")
public class CommonReferenceType extends BaseEntity implements Selectable {

    private static final long serialVersionUID = -282960210449513007L;

    @NotNull
    private String title;

    @Override
    public String getSelectorId() {
        return String.valueOf(getId());
    }

    @Override
    public String getSelectorTitle() {
        return title;
    }

}
