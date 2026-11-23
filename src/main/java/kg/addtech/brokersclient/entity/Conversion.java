package kg.addtech.brokersclient.entity;

import kg.addtech.brokersclient.entity.base.AuditedEntity;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.enumerated.ConversionType;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Conversion extends AuditedEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference currentCurrency;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference targetCurrency;

    @NotNull
    @Column(precision = 19, scale = 8)
    BigDecimal sum;

    @Column(precision = 19, scale = 8)
    BigDecimal exchangeRate;

    @Column(precision = 19, scale = 8)
    BigDecimal resultSum;

    @Column(precision = 19, scale = 8)
    BigDecimal commissionSum;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference commissionCurrency;

    @Enumerated(EnumType.STRING)
    ConversionType commissionSource;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    BankRequisites currentBankRequisites;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    CryptoRequisites currentCryptoRequisites;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    BankRequisites targetBankRequisites;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    CryptoRequisites targetCryptoRequisites;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference status;

    @NotNull
    @Enumerated(EnumType.STRING)
    ActionType type;

    @NotNull
    Boolean marketRate;

    @NotNull
    Boolean currentIsCrypto;

    @NotNull
    Boolean targetIsCrypto;

    @NotNull
    Boolean reverseExchangeRate;
}
