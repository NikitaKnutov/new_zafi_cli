package kg.addtech.brokersclient.controller.web;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.repository.HistoryRepository;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.util.RedirectUtil;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@AllArgsConstructor
@RequestMapping("/")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class HomeController {

    HistoryService historyService;
    HistoryRepository repository;
    EmployeeService employeeService;

    @GetMapping
    public ModelAndView get(
            @AuthenticationPrincipal EmployeePrincipalDto principal
    ) {
        if (principal.hasRole("ROLE_ADMIN")) {
            return RedirectUtil.redirect("/employee");
        }
        if (principal.hasRole("ROLE_BROKER")) {
            return RedirectUtil.redirect("/commissions");
        }
        Employee employee = employeeService.findById(principal.getId());
        return new ModelAndView("home")
                .addObject("bankAccounts", historyService.getClientBankAccount(employee))
                .addObject("purseAccounts", historyService.getClientPurseAccount(employee));
    }

}
