package kg.addtech.brokersclient.entity;

import kg.addtech.brokersclient.entity.base.AuditedEntity;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.enumerated.ActionType;
import lombok.*;
import org.hibernate.envers.Audited;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

@Getter
@Setter
@Entity
@Audited
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Commission extends AuditedEntity {

    @NotNull
    @ManyToOne
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference type;

    @NotNull
    @ManyToOne
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference currency;

    @NotNull
    Double percent;

    @NotNull
    @Column(precision = 19, scale = 8)
    BigDecimal commissionSum;

    @NotNull
    String comment;

    @NotNull
    Boolean brokersCommission;

    @NotNull
    @ManyToOne
    @Audited(targetAuditMode = NOT_AUDITED)
    Output output;

    @NotNull
    @Enumerated(EnumType.STRING)
    ActionType actionType;

}
