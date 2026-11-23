package kg.addtech.brokersclient.controller.api;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.form.requisites.HistoryForm;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.resource.datatable.requisites.BankRequisitesResource;
import kg.addtech.brokersclient.resource.datatable.requisites.CryptoRequisitesResource;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.requisites.BankRequisitesService;
import kg.addtech.brokersclient.service.requisites.CryptoRequisitesService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/api/requisites")
public class RequisitesApiController {

    HistoryService historyService;
    BankRequisitesService bankRequisitesService;
    CryptoRequisitesService cryptoRequisitesService;

    @GetMapping
    public List<HistoryForm> history(
            @RequestParam("requisitesId") Long requisitesId,
            @RequestParam("currencyId") Long currencyId
    ) {
        return historyService.findByCurrencyIdAndBankId(requisitesId, currencyId);
    }

    @GetMapping("/crypto")
    public List<HistoryForm> historyCrypto(
            @RequestParam("requisitesId") Long requisitesId,
            @RequestParam("currencyId") Long currencyId
    ) {
        return historyService.findByCurrencyIdAndBankId(requisitesId, currencyId);
    }

    @PostMapping("/bank/table")
    public TableResource<BankRequisitesResource> bank(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = BankRequisites.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return bankRequisitesService.findAll(predicate, requestData, principal);
    }

    @PostMapping("/crypto/table")
    public TableResource<CryptoRequisitesResource> crypto(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = CryptoRequisites.class) Predicate predicate,
            @RequestBody TableRequestData requestData
    ) {
        return cryptoRequisitesService.findAll(predicate, requestData, principal);
    }

}
