package kg.addtech.brokersclient.entity.reference;

import kg.addtech.brokersclient.component.Selectable;
import kg.addtech.brokersclient.entity.base.BaseEntity;
import lombok.*;
import lombok.experimental.Accessors;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "ref_common_reference")
public class CommonReference extends BaseEntity implements Selectable {

    private static final long serialVersionUID = 1519273511390280643L;

    @NotNull
    private String title;

    @NotNull
    private String code;

    @Column(columnDefinition = "boolean default true")
    private boolean enabled;

    @ManyToOne
    @JoinColumn(name = "parent_id")
    private CommonReference parent;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "type_id")
    private CommonReferenceType type;

    @Override
    public String getSelectorId() {
        return String.valueOf(getId());
    }

    @Override
    public String getSelectorTitle() {
        return title;
    }
}
