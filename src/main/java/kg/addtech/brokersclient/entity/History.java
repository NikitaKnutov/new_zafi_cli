package kg.addtech.brokersclient.entity;

import kg.addtech.brokersclient.entity.base.TimedEntity;
import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.enumerated.ConversionType;
import kg.addtech.brokersclient.enumerated.HistoryStatus;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class History extends TimedEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    CommonReference currency;

    @NotNull
    @Column(precision = 19, scale = 8)
    BigDecimal sum;

    @NotNull
    @Enumerated(EnumType.STRING)
    ActionType type;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    Employee client;

    @ManyToOne
    @JoinColumn(name = "bank_requisites")
    BankRequisites bankRequisites;

    @ManyToOne
    @JoinColumn(name = "broker_bank_requisites")
    BankRequisites brokerBankRequisites;

    @ManyToOne
    @JoinColumn(name = "purse_requisites")
    CryptoRequisites purseRequisites;

    @ManyToOne
    @JoinColumn(name = "broker_purse_requisites")
    CryptoRequisites brokerPurseRequisites;

    @NotNull
    @Enumerated(EnumType.STRING)
    HistoryStatus status;

    @OneToOne(mappedBy = "history")
    Input input;

    @OneToOne(mappedBy = "history")
    Output output;

    @ManyToOne
    Conversion conversion;

    @Enumerated(EnumType.STRING)
    ConversionType conversionType;

}
