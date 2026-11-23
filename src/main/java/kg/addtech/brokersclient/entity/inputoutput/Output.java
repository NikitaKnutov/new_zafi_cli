package kg.addtech.brokersclient.entity.inputoutput;

import kg.addtech.brokersclient.entity.Attachment;
import kg.addtech.brokersclient.entity.History;
import kg.addtech.brokersclient.entity.base.AuditedEntity;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.enumerated.ActionType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;

import java.math.BigDecimal;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

@Getter
@Setter
@Audited
@Entity
@NoArgsConstructor
public class Output extends AuditedEntity {

    String contractNumber;
    String bill;

    @Column(precision = 19, scale = 8)
    BigDecimal sum;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference currency;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference brokerBankDetails;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    Attachment attachment;

    String comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference status;

    @Column(precision = 19, scale = 8)
    BigDecimal brokerageCommission;

    @Column(precision = 19, scale = 8)
    BigDecimal otherCommission;

    @Column(precision = 19, scale = 8)
    BigDecimal totalSum;

    @Column(precision = 19, scale = 8)
    BigDecimal totalCommission;

    @Enumerated(EnumType.STRING)
    ActionType type;

    @ManyToOne
    @Audited(targetAuditMode = NOT_AUDITED)
    @JoinColumn(name = "bank_requisites")
    BankRequisites bankRequisites;

    @ManyToOne
    @Audited(targetAuditMode = NOT_AUDITED)
    @JoinColumn(name = "broker_bank_requisites")
    BankRequisites brokerBankRequisites;

    @ManyToOne
    @Audited(targetAuditMode = NOT_AUDITED)
    @JoinColumn(name = "purse_requisites")
    CryptoRequisites purseRequisites;

    @ManyToOne
    @Audited(targetAuditMode = NOT_AUDITED)
    @JoinColumn(name = "broker_purse_requisites")
    CryptoRequisites brokerPurseRequisites;

    @OneToOne
    @Audited(targetAuditMode = NOT_AUDITED)
    History history;


}
