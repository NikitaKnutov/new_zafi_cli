package kg.addtech.brokersclient.resource.datatable.base;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import org.springframework.hateoas.RepresentationModel;

import java.util.List;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TableResource<T> extends RepresentationModel<TableResource<T>> {

    private Integer draw;
    private Long recordsTotal;
    private Long recordsFiltered;

    private List<T> data;
}
