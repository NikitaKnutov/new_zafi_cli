package kg.addtech.brokersclient.table.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TableRequestData {

    private Integer draw;

    private Integer start;

    private Integer length;

    private List<Column> columns;

    private List<Order> order;

    private static final int DEFAULT_PAGE_SIZE = 10;

    public Pageable getPageable() {
        // Normalize both start and length up front so the same sanitized values feed
        // both the page-index calculation and PageRequest.of — which rejects size<=0
        // (IllegalArgumentException).
        int safeStart = Math.max(start == null ? 0 : start, 0);
        int safeLength = (length == null || length <= 0) ? DEFAULT_PAGE_SIZE : length;
        int page = safeStart / safeLength;

        Sort sort = Sort.unsorted();
        if (order != null && !order.isEmpty() && columns != null) {
            List<Sort.Order> list = new ArrayList<>();
            for (Order o : order) {
                String property = columns.get(o.getColumn()).getName();
                list.add(new Sort.Order(Sort.Direction.fromString(o.getDir()), property, Sort.NullHandling.NULLS_LAST));
            }
            sort = Sort.by(list);
        }

        return PageRequest.of(page, safeLength, sort);
    }
}
