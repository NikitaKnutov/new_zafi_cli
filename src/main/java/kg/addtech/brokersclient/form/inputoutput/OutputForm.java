package kg.addtech.brokersclient.form.inputoutput;

import kg.addtech.brokersclient.entity.Attachment;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.form.AttachmentForm;
import kg.addtech.brokersclient.util.MoneyValue;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OutputForm {

    Long id;

    String clientFio;

    @NotBlank
    String contractNumber;

    @NotNull
    String bill;

    @NotNull
    String sum;

    String brokerageCommission;

    String totalSum;

    String totalCommission;

    @NotNull
    CommonReference currency;

    AttachmentForm attachmentForm;
    Attachment attachment;

    String comment;

    BankRequisites bankRequisites;

    @NotNull
    BankRequisites clientBankRequisites;

    String otherCommission;

    public OutputForm(Output entity) {
        this.clientFio = entity.getCreatedBy().getFullName();
        this.contractNumber = entity.getContractNumber();
        this.bill = entity.getBill();
        this.sum = MoneyValue.format(entity.getSum());
        this.brokerageCommission = MoneyValue.format(entity.getBrokerageCommission());
        this.totalSum = MoneyValue.format(entity.getTotalSum());
        this.currency = entity.getCurrency();
        this.bankRequisites = entity.getBrokerBankRequisites();
        this.clientBankRequisites = entity.getBankRequisites();
        this.attachment = entity.getAttachment();
        this.comment = entity.getComment();
        this.id = entity.getId();
        this.otherCommission = MoneyValue.format(entity.getOtherCommission());
        this.totalCommission = MoneyValue.format(entity.getTotalCommission());
    }

    public BigDecimal getSumAmount() {
        return MoneyValue.parse(sum);
    }

    public BigDecimal getBrokerageCommissionAmount() {
        return MoneyValue.parse(brokerageCommission);
    }

    public BigDecimal getTotalSumAmount() {
        return MoneyValue.parse(totalSum);
    }

    public BigDecimal getTotalCommissionAmount() {
        return MoneyValue.parse(totalCommission);
    }

    public BigDecimal getOtherCommissionAmount() {
        return MoneyValue.parse(otherCommission);
    }
}
