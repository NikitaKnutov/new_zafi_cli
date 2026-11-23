package kg.addtech.brokersclient.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import kg.addtech.brokersclient.component.Selectable;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

@Relation(collectionRelation = "list")
public class SelectOptionResource extends RepresentationModel<SelectOptionResource> implements Selectable {

    @JsonProperty("id")
    public String id;

    private String title;

    public SelectOptionResource() {
    }

    public String getTitle() {
        return this.title;
    }

    public SelectOptionResource setTitle(String title) {
        this.title = title;
        return this;
    }

    @Override
    public String getSelectorId() {
        return id;
    }

    @Override
    public String getSelectorTitle() {
        return title;
    }
}
