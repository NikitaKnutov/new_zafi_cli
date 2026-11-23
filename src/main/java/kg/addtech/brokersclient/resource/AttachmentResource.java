package kg.addtech.brokersclient.resource;

import kg.addtech.brokersclient.entity.Attachment;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AttachmentResource {
    private Long id;
    private String uid;

    public AttachmentResource(Attachment reason) {
        this.id = reason.getId();
        this.uid = reason.getUid();
    }
}
