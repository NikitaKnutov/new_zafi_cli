package kg.addtech.brokersclient.assembler;

import kg.addtech.brokersclient.component.Selectable;
import kg.addtech.brokersclient.resource.SelectOptionResource;
import org.springframework.hateoas.server.mvc.RepresentationModelAssemblerSupport;

public class SelectOptionResourceAssembler<T extends Selectable> extends RepresentationModelAssemblerSupport<T, SelectOptionResource> {

    public SelectOptionResourceAssembler(Class<?> controllerClass) {
        super(controllerClass, SelectOptionResource.class);
    }

    @Override
    public SelectOptionResource toModel(T selectable) {
        SelectOptionResource resource = createModelWithId(selectable.getSelectorId(), selectable);

        resource.id = (selectable.getSelectorId());
        resource.setTitle(selectable.getSelectorTitle());

        return resource;
    }
}
