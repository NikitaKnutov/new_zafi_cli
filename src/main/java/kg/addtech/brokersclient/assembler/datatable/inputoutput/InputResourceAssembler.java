package kg.addtech.brokersclient.assembler.datatable.inputoutput;

import kg.addtech.brokersclient.assembler.datatable.base.DataTableResourceAssembler;
import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.resource.datatable.inputoutput.InputResource;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Component
public class InputResourceAssembler extends DataTableResourceAssembler<Input, InputResource> {

    public InputResourceAssembler() {
        super(InputResource.class);
    }

    @Override
    public InputResource toModel(Input input) {
        InputResource resource = createModelWithId(input.getId(), input);
        resource.id = input.getId().toString();
        resource.setClient(input.getCreatedBy().getFullName());
        resource.setContractNumber(input.getContractNumber());
        resource.setBill(input.getBill());
        resource.setSum(formatMoney(input.getSum(), input.getType()));
        resource.setCurrency(input.getCurrency().getSelectorTitle());
        resource.setBrokerBankDetails(Objects.nonNull(input.getBrokerBankRequisites()) ? input.getBrokerBankRequisites().getSelectorTitle() : "");
        resource.setPurse(Objects.nonNull(input.getPurseRequisites()) ? input.getPurseRequisites().getSelectorTitle() : "");
        resource.setAttachment("");
        resource.setComment(input.getComment());
        return resource;
    }

    private String formatMoney(BigDecimal value, ActionType type) {
        if (value == null) {
            return "";
        }
        int scale = ActionType.CRYPTO_INPUT.equals(type) ? 8 : 2;
        return value.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }
}
