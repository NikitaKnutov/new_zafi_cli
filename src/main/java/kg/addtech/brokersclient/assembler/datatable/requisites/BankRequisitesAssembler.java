package kg.addtech.brokersclient.assembler.datatable.requisites;

import kg.addtech.brokersclient.assembler.datatable.base.DataTableResourceAssembler;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.resource.datatable.requisites.BankRequisitesResource;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class BankRequisitesAssembler extends DataTableResourceAssembler<BankRequisites, BankRequisitesResource> {

    public BankRequisitesAssembler() {
        super(BankRequisitesResource.class);
    }

    @Override
    public BankRequisitesResource toModel(BankRequisites bankRequisites) {
        BankRequisitesResource resource = createModelWithId(bankRequisites.getId(), bankRequisites);
        resource.setCurrentAccount(bankRequisites.getCurrentAccount());
        resource.setBiq(bankRequisites.getBiq().toString());
        resource.setBankName(bankRequisites.getBankName());
        resource.setSwiftCode(bankRequisites.getSwiftCode());
        resource.setActivityStatus(Objects.isNull(bankRequisites.getStatus()) || !bankRequisites.getStatus() ? "Не активен" : "Активен");
        resource.setComment(bankRequisites.getComment());
        resource.setCurrency(
                bankRequisites.getCurrency().stream()
                        .map(CommonReference::getSelectorTitle)
                        .collect(Collectors.joining(", ")));

        return resource;
    }
}
