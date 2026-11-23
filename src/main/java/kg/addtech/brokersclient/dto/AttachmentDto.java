package kg.addtech.brokersclient.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AttachmentDto {
    private Long id;
    private String uid;
    private String originalFilename;
}
