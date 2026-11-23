package kg.addtech.brokersclient.form.reference;

import com.sun.istack.NotNull;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.reference.CommonReferenceType;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CommonReferenceForm {

    Long id;

    @NotNull
    CommonReferenceType type;

    @NotNull
    String title;

    @NotNull
    String code;

    @NotNull
    Boolean enabled;

    public CommonReferenceForm(CommonReference commonReference) {
        this.id = commonReference.getId();
        this.type = commonReference.getType();
        this.title = commonReference.getTitle();
        this.code = commonReference.getCode();
        this.enabled = commonReference.isEnabled();
    }
}
