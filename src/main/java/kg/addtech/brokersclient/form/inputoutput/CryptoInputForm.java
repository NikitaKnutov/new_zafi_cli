package kg.addtech.brokersclient.form.inputoutput;

import kg.addtech.brokersclient.entity.Attachment;
import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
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
public class CryptoInputForm {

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

    @NotNull
    CryptoRequisites purse;

    AttachmentForm attachmentForm;

    Attachment attachment;

    String comment;

    public CryptoInputForm(Input input) {
        this.clientFio = input.getCreatedBy().getFullName();
        this.id = input.getId();
        this.contractNumber = input.getContractNumber();
        this.bill = input.getBill();
        this.sum = MoneyValue.format(input.getSum());
        this.currency = input.getCurrency();
        this.purse = input.getBrokerPurseRequisites();
        this.attachment = input.getAttachment();
        this.comment = input.getComment();
    }

    public BigDecimal getSumAmount() {
        return MoneyValue.parse(sum);
    }
}
