package kg.addtech.brokersclient.controller.web;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.assembler.SelectOptionResourceAssembler;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.reference.CommonReferenceType;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.repository.reference.CommonReferenceTypeRepository;
import kg.addtech.brokersclient.resource.SelectOptionResource;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import kg.addtech.brokersclient.service.reference.CommonReferenceTypeService;
import kg.addtech.brokersclient.service.requisites.BankRequisitesService;
import kg.addtech.brokersclient.service.requisites.CryptoRequisitesService;
import kg.addtech.brokersclient.service.security.SecurityRoleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.PagedModel;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/reference/")
public class ReferenceController {

    CommonReferenceService commonReferenceService;
    CommonReferenceTypeRepository commonReferenceTypeRepository;
    EmployeeService employeeService;
    SecurityRoleService securityRoleService;
    CommonReferenceTypeService commonReferenceTypeService;
    BankRequisitesService bankRequisitesService;
    CryptoRequisitesService cryptoRequisitesService;

    @GetMapping("/empty-list")
    public PagedModel<SelectOptionResource> emptyList(
            @PageableDefault Pageable page,
            PagedResourcesAssembler<Employee> pagedAssembler
    ) {
        return pagedAssembler.toModel(new PageImpl<>(Collections.emptyList(), page, 0), new SelectOptionResourceAssembler<>(ReferenceController.class));
    }

    @GetMapping("/employee")
    public PagedModel<SelectOptionResource> employee(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            PagedResourcesAssembler<Employee> pagedAssembler,
            @RequestParam(value = "q", required = false) String query,
            @PageableDefault Pageable pageable
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return pagedAssembler.toModel(
                employeeService.findAll(null, pageable, employee, query),
                new SelectOptionResourceAssembler<>(ReferenceController.class)
        );
    }

    @GetMapping("/security-role")
    public PagedModel<SelectOptionResource> roles(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            PagedResourcesAssembler<SecurityRole> pagedAssembler,
            @QuerydslPredicate(root = SecurityRole.class) Predicate predicate,
            @PageableDefault Pageable pageable
    ) {
        return pagedAssembler.toModel(
                securityRoleService.findAll(predicate, pageable),
                new SelectOptionResourceAssembler<>(ReferenceController.class)
        );
    }

    @GetMapping("/bank/requisites")
    public PagedModel<SelectOptionResource> bankRequisites(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            PagedResourcesAssembler<BankRequisites> pagedAssembler,
            @QuerydslPredicate(root = BankRequisites.class) Predicate predicate,
            @PageableDefault Pageable pageable
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return pagedAssembler.toModel(
                bankRequisitesService.findAll(predicate, pageable, employee),
                new SelectOptionResourceAssembler<>(ReferenceController.class)
        );
    }


    @GetMapping("/crypto/requisites")
    public PagedModel<SelectOptionResource> cryptoRequisites(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            PagedResourcesAssembler<CryptoRequisites> pagedAssembler,
            @QuerydslPredicate(root = CryptoRequisites.class) Predicate predicate,
            @PageableDefault Pageable pageable
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return pagedAssembler.toModel(
                cryptoRequisitesService.findAll(predicate, pageable, employee),
                new SelectOptionResourceAssembler<>(ReferenceController.class)
        );
    }


    @GetMapping("/broker/bank/requisites")
    public PagedModel<SelectOptionResource> brokerBankRequisites(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            PagedResourcesAssembler<BankRequisites> pagedAssembler,
            @QuerydslPredicate(root = BankRequisites.class) Predicate predicate,
            @PageableDefault Pageable pageable
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return pagedAssembler.toModel(
                bankRequisitesService.brokersRequisites(predicate, pageable, employee),
                new SelectOptionResourceAssembler<>(ReferenceController.class)
        );
    }


    @GetMapping("/broker/crypto/requisites")
    public PagedModel<SelectOptionResource> brokerCryptoRequisites(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            PagedResourcesAssembler<CryptoRequisites> pagedAssembler,
            @QuerydslPredicate(root = CryptoRequisites.class) Predicate predicate,
            @PageableDefault Pageable pageable
    ) {
        Employee employee = employeeService.findById(principal.getId());
        return pagedAssembler.toModel(
                cryptoRequisitesService.brokersRequisites(predicate, pageable, employee),
                new SelectOptionResourceAssembler<>(ReferenceController.class)
        );
    }

    @GetMapping("/common-reference-type")
    public PagedModel<SelectOptionResource> commonReferenceType(
            PagedResourcesAssembler<CommonReferenceType> pagedAssembler,
            @QuerydslPredicate(root = CommonReferenceType.class) Predicate predicate,
            @PageableDefault Pageable pageable
    ) {
        return pagedAssembler.toModel(
                commonReferenceTypeService.findAll(predicate, pageable),
                new SelectOptionResourceAssembler<>(ReferenceController.class)
        );
    }

    @GetMapping("/common-reference")
    public PagedModel<SelectOptionResource> commonReference(
            PagedResourcesAssembler<CommonReference> pagedAssembler,
            @QuerydslPredicate(root = CommonReference.class) Predicate predicate,
            @PageableDefault Pageable pageable
    ) {
        return pagedAssembler.toModel(
                commonReferenceService.findAll(predicate, pageable),
                new SelectOptionResourceAssembler<>(ReferenceController.class)
        );
    }

    @GetMapping("/client-currency")
    public PagedModel<SelectOptionResource> clientCurrency(
            PagedResourcesAssembler<CommonReference> pagedAssembler,
            @QuerydslPredicate(root = CommonReference.class) Predicate predicate,
            @PageableDefault Pageable pageable
    ) {
        return pagedAssembler.toModel(
                commonReferenceService.clientCurrency(predicate, pageable),
                new SelectOptionResourceAssembler<>(ReferenceController.class)
        );
    }

    @GetMapping("/client-purse")
    public PagedModel<SelectOptionResource> clientPurse(
            PagedResourcesAssembler<CommonReference> pagedAssembler,
            @QuerydslPredicate(root = CommonReference.class) Predicate predicate,
            @PageableDefault Pageable pageable
    ) {
        return pagedAssembler.toModel(
                commonReferenceService.clientPurse(predicate, pageable),
                new SelectOptionResourceAssembler<>(ReferenceController.class)
        );
    }


    @GetMapping("/common-reference-parent")
    public PagedModel<SelectOptionResource> commonReferenceParent(
            PagedResourcesAssembler<CommonReference> pagedAssembler,
            @QuerydslPredicate(root = CommonReference.class) Predicate predicate,
            @PageableDefault Pageable pageable
    ) {
        return pagedAssembler.toModel(
                commonReferenceService.findParents(predicate, pageable),
                new SelectOptionResourceAssembler<>(ReferenceController.class)
        );
    }

}
