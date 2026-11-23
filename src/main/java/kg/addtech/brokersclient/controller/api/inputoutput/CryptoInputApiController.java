package kg.addtech.brokersclient.controller.api.inputoutput;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.resource.datatable.inputoutput.InputResource;
import kg.addtech.brokersclient.service.inputoutput.CryptoInputService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/crypto/input")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CryptoInputApiController {

    CryptoInputService service;

    @PostMapping("/table")
    public TableResource<InputResource> all(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findAll(predicate, requestData, principal);
    }

    @PostMapping("/table-canceled")
    public TableResource<InputResource> canceled(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findCanceled(predicate, requestData, principal);
    }

    @PostMapping("/table-confirmed")
    public TableResource<InputResource> confirmed(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findConfirmed(predicate, requestData, principal);
    }

    @PostMapping("/table-canceled-by-client")
    public TableResource<InputResource> canceledByClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findCanceledByClient(predicate, requestData, principal);
    }

    @PostMapping("/table-confirmed-by-client")
    public TableResource<InputResource> confirmedByClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findConfirmedByClient(predicate, requestData, principal);
    }

    @PostMapping("/table-executed")
    public TableResource<InputResource> executed(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return service.findExecuted(predicate, requestData, principal);
    }


    @GetMapping("/count/all")
    public Long countAll(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate
    ) {
        return service.findAllCount(predicate, principal);
    }

    @GetMapping("/count")
    public Long countNew(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate
    ) {
        return service.findNewCount(predicate, principal);
    }

    @GetMapping("/canceled-count")
    public Long countCanceled(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate
    ) {
        return service.canceledCount(predicate, principal);
    }

    @GetMapping("/confirmed-count")
    public Long countConfirmed(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate
    ) {
        return service.confirmedCount(predicate, principal);
    }

    @GetMapping("/executed-count")
    public Long countExecuted(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate
    ) {
        return service.executedCount(predicate, principal);
    }

    @GetMapping("/confirmed-by-client-count")
    public Long countCanceledByClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate
    ) {
        return service.confirmedCountByClient(predicate, principal);
    }

    @GetMapping("/canceled-by-client-count")
    public Long countConfirmedByClient(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Input.class) Predicate predicate
    ) {
        return service.canceledCountByClient(predicate, principal);
    }
}
