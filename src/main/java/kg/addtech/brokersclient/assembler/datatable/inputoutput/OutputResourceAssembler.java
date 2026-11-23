package kg.addtech.brokersclient.assembler.datatable.inputoutput;

import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.assembler.datatable.base.DataTableResourceAssembler;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.resource.datatable.inputoutput.OutputResource;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Component
public class OutputResourceAssembler extends DataTableResourceAssembler<Output, OutputResource> {

    public OutputResourceAssembler() {
        super(OutputResource.class);
    }

    @Override
    public OutputResource toModel(Output output) {
        OutputResource resource = createModelWithId(output.getId(), output);
        resource.id = output.getId().toString();
        resource.setClient(output.getCreatedBy().getFullName());
        resource.setContractNumber(output.getContractNumber());
        resource.setBill(output.getBill());
        resource.setSum(formatMoney(output.getSum(), output.getType()));
        resource.setCurrency(output.getCurrency().getSelectorTitle());
        resource.setBrokerBankDetails(Objects.nonNull(output.getBrokerBankRequisites()) ? output.getBrokerBankRequisites().getSelectorTitle() : "");
        resource.setPurse(Objects.nonNull(output.getPurseRequisites()) ? output.getPurseRequisites().getSelectorTitle() : "");
        resource.setAttachment("");
        resource.setComment(output.getComment());
        resource.setBrokerageCommission(formatMoney(output.getBrokerageCommission(), output.getType()));
        resource.setTotalSum(formatMoney(output.getTotalSum(), output.getType()));
        return resource;
    }

    private String formatMoney(BigDecimal value, ActionType type) {
        if (value == null) {
            return "";
        }
        int scale = ActionType.CRYPTO_OUTPUT.equals(type) ? 8 : 2;
        return value.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }
}
