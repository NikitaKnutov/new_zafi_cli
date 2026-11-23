package kg.addtech.brokersclient.controller.api.inputoutput;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.resource.datatable.inputoutput.OutputResource;
import kg.addtech.brokersclient.service.inputoutput.CryptoOutputService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/crypto/output")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CryptoOutputApiController {

    CryptoOutputService service;


    @PostMapping("/table")
    public TableResource<OutputResource> all(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findAll(predicate, requestData, principal);
    }

    @PostMapping("/table-canceled")
    public TableResource<OutputResource> canceled(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findCanceled(predicate, requestData, principal);
    }

    @PostMapping("/table-confirmed")
    public TableResource<OutputResource> confirmed(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findConfirmed(predicate, requestData, principal);
    }

    @PostMapping("/table-canceled-by-client")
    public TableResource<OutputResource> canceledByClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findCanceledByClient(predicate, requestData, principal);
    }

    @PostMapping("/table-confirmed-by-client")
    public TableResource<OutputResource> confirmedByClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findConfirmedByClient(predicate, requestData, principal);
    }

    @PostMapping("/table-executed")
    public TableResource<OutputResource> executed(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findExecuted(predicate, requestData, principal);
    }


    @GetMapping("/count/all")
    public Long countAll(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate
    ) {
        return service.findAllCount(predicate, principal);
    }

    @GetMapping("/count")
    public Long countNew(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate
    ) {
        return service.findNewCount(predicate, principal);
    }

    @GetMapping("/canceled-count")
    public Long countCanceled(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate
    ) {
        return service.canceledCount(predicate, principal);
    }

    @GetMapping("/confirmed-count")
    public Long countConfirmed(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate
    ) {
        return service.confirmedCount(predicate, principal);
    }

    @GetMapping("/executed-count")
    public Long countExecuted(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate
    ) {
        return service.executedCount(predicate, principal);
    }

    @GetMapping("/confirmed-by-client-count")
    public Long countCanceledByClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate
    ) {
        return service.confirmedCountByClient(predicate, principal);
    }

    @GetMapping("/canceled-by-client-count")
    public Long countConfirmedByClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Output.class) Predicate predicate
    ) {
        return service.canceledCountByClient(predicate, principal);
    }
}
