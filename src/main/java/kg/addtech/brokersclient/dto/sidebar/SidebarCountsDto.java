package kg.addtech.brokersclient.dto.sidebar;

import lombok.Builder;
import lombok.Getter;

/**
 * DTO для передачи всех счётчиков sidebar'а в одном запросе.
 */
@Getter
@Builder
public class SidebarCountsDto {

    private final long inputCount;
    private final long outputCount;
    private final long cryptoInputCount;
    private final long cryptoOutputCount;
    private final long conversionNewCount;
}