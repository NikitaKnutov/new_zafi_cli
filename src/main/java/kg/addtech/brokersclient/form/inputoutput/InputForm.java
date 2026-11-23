package kg.addtech.brokersclient.form.inputoutput;

import kg.addtech.brokersclient.entity.Attachment;
import kg.addtech.brokersclient.entity.inputoutput.Input;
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
public class InputForm {

    Long id;

    String clientFio;

    @NotBlank
    String contractNumber;

    @NotNull
    String bill;

    @NotNull
    String sum;

    @NotNull
    CommonReference currency;

    AttachmentForm attachmentForm;

    Attachment attachment;

    @NotNull
    BankRequisites bankRequisites;

    String comment;

    public InputForm(Input input) {
        this.clientFio = input.getCreatedBy().getFullName();
        this.id = input.getId();
        this.contractNumber = input.getContractNumber();
        this.bill = input.getBill();
        this.sum = MoneyValue.format(input.getSum());
        this.currency = input.getCurrency();
        this.bankRequisites = input.getBrokerBankRequisites();
        this.attachment = input.getAttachment();
        this.comment = input.getComment();
    }

    public BigDecimal getSumAmount() {
        return MoneyValue.parse(sum);
    }
}
