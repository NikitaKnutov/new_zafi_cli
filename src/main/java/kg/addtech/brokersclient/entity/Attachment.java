package kg.addtech.brokersclient.entity;

import kg.addtech.brokersclient.entity.base.TimedEntity;
import lombok.*;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Attachment extends TimedEntity {

    private static final long serialVersionUID = -4864698012634329097L;

    @NotNull
    private String originalFilename;

    @NotNull
    private String fileLocation;

    @NotNull
    private String uid;

    private String description;

}
