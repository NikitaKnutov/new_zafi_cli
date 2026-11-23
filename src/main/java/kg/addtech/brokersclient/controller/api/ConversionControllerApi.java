package kg.addtech.brokersclient.controller.api;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.resource.datatable.ConversionResource;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.service.ConversionsService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/conversion")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class ConversionControllerApi {

    ConversionsService conversionsService;

    @PostMapping("/{status}")
    public TableResource<ConversionResource> table(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Conversion.class) Predicate predicate,
            @RequestBody TableRequestData requestData,
            @PathVariable String status
    ) {
        return conversionsService.findAll(predicate, requestData, principal, status);
    }

    @GetMapping("/{status}/count")
    public Long count(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Conversion.class) Predicate predicate,
            @PathVariable String status
    ) {
        return conversionsService.count(predicate, principal, status);
    }

}
