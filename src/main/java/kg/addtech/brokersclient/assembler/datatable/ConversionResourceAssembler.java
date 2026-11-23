package kg.addtech.brokersclient.assembler.datatable;

import kg.addtech.brokersclient.assembler.datatable.base.DataTableResourceAssembler;
import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.resource.datatable.ConversionResource;
import kg.addtech.brokersclient.util.TimeHelper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;

@Component
public class ConversionResourceAssembler extends DataTableResourceAssembler<Conversion, ConversionResource> {

    public ConversionResourceAssembler() {
        super(ConversionResource.class);
    }

    @Override
    public ConversionResource toModel(Conversion entity) {
        ConversionResource resource = createModelWithId(entity.getId(), entity);
        resource.setCreatedAt(entity.getCreatedAt().format(TimeHelper.DATE_TIME_FORMATTER));
        resource.setCurrentCurrency(entity.getCurrentCurrency().getSelectorTitle());
        resource.setTargetCurrency(entity.getTargetCurrency().getSelectorTitle());
        if (Objects.nonNull(entity.getSum())) {
            resource.setSum(entity.getSum().toPlainString());
        } else {
            resource.setSum("");
        }
        resource.setExchangeRate(Objects.nonNull(entity.getExchangeRate()) ? entity.getExchangeRate().toString() : "");
        resource.setResultSum(Objects.nonNull(entity.getResultSum()) ? entity.getResultSum().toString() : "");
        resource.setCreatedBy(entity.getCreatedBy().getSelectorTitle());
        return resource;
    }
}
