package kg.addtech.brokersclient.assembler.datatable.requisites;

import kg.addtech.brokersclient.assembler.datatable.base.DataTableResourceAssembler;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.resource.datatable.requisites.CryptoRequisitesResource;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class CryptoRequisitesAssembler extends DataTableResourceAssembler<CryptoRequisites, CryptoRequisitesResource> {

    public CryptoRequisitesAssembler() {
        super(CryptoRequisitesResource.class);
    }

    @Override
    public CryptoRequisitesResource toModel(CryptoRequisites cryptoRequisites) {
        CryptoRequisitesResource resource = createModelWithId(cryptoRequisites.getId(), cryptoRequisites);
        resource.setAddressCrypto(cryptoRequisites.getAddressCrypto().toString());
        resource.setNetwork(cryptoRequisites.getNetwork().getSelectorTitle());
        resource.setCryptoType(cryptoRequisites.getCryptoType().getSelectorTitle());
        resource.setComment(cryptoRequisites.getComment());
        resource.setCurrency(
                cryptoRequisites.getCurrency().stream()
                        .map(CommonReference::getSelectorTitle)
                        .collect(Collectors.joining(", ")));
        return resource;
    }
}
