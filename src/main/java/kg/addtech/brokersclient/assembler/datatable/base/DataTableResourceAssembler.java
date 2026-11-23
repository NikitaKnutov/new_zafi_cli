package kg.addtech.brokersclient.assembler.datatable.base;

import kg.addtech.brokersclient.entity.base.BaseEntity;
import kg.addtech.brokersclient.resource.datatable.base.BaseResource;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.table.core.TableRequestData;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;

import java.util.ArrayList;
import java.util.List;

abstract public class DataTableResourceAssembler<T extends BaseEntity, D extends BaseResource> extends RepresentationModelAssemblerSupport<T, D> {

    // Void.class is a deliberate placeholder: RepresentationModelAssemblerSupport's constructor
    // requires a non-null controllerClass, but we override createModelWithId below to skip the
    // HAL self-link generation that would use it. The DataTables endpoints do not expose
    // _links to clients (no consumer reads them), so building the link is dead work.
    public DataTableResourceAssembler(Class<D> resourceType) {
        super(Void.class, resourceType);
    }

    public TableResource<D> toTableResource(Page<T> page, TableRequestData requestData) {
        TableResource<D> tableResource = new TableResource<>();

        // new ArrayList<>(...) keeps the list mutable, matching the contract of the
        // old HATEOAS toResources(...) that returned a fresh ArrayList.
        // Stream.toList() returns an unmodifiable List (Java 16+) which would be a
        // silent breaking change for any future caller that mutates tableResource.getData().
        List<D> data = new ArrayList<>(toCollectionModel(page.getContent()).getContent());

        tableResource.setDraw(requestData.getDraw() + 1);
        tableResource.setRecordsTotal(page.getTotalElements());
        tableResource.setRecordsFiltered(page.getTotalElements());
        tableResource.setData(data);

        return tableResource;
    }

    @Override
    protected D createModelWithId(Object id, T entity) {
        D d = instantiateModel(entity);
        d.setUuid(entity.getId().toString());
        return d;
    }
}
