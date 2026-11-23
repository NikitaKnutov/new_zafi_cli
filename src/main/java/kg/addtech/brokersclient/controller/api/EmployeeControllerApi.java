package kg.addtech.brokersclient.controller.api;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.resource.EmployeeViewResource;
import kg.addtech.brokersclient.resource.datatable.EmployeeResource;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employee")
public class EmployeeControllerApi {

    private final EmployeeService employeeService;

    public EmployeeControllerApi(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping("/table")
    public TableResource<EmployeeResource> employees(
            @AuthenticationPrincipal EmployeePrincipalDto principal,
            @QuerydslPredicate(root = Employee.class) Predicate predicate,
            @RequestBody TableRequestData requestData) {
        return employeeService.findAllAsTable(predicate, requestData, principal);
    }

    @GetMapping
    public EmployeeViewResource employee(@RequestParam Long id) {
        return employeeService.getById(id);
    }

}
