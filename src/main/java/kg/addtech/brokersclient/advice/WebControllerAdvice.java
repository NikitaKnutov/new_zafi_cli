package kg.addtech.brokersclient.advice;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.security.SecuritySidebar;
import kg.addtech.brokersclient.util.BigDecimalPropertyEditor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@ControllerAdvice(basePackages = {"kg.addtech.brokersclient.controller.web"})
public class WebControllerAdvice {

    private final Set<String> URLS = Set.of(
            "/input", "/input/canceled", "/input/confirmed", "/input/executed", "/input/confirmed-by-client", "/input/canceled-by-client",
            "/output", "/output/canceled", "/output/confirmed", "/output/executed", "/output/confirmed-by-client", "/output/canceled-by-client",
            "/crypto/input", "/crypto/input/canceled", "/crypto/input/confirmed", "/crypto/input/executed", "/crypto/input/confirmed-by-client", "/crypto/input/canceled-by-client",
            "/crypto/output", "/crypto/output/canceled", "/crypto/output/confirmed", "/crypto/output/executed", "/crypto/output/confirmed-by-client", "/crypto/output/canceled-by-client",
            "/conversion/new",
            "/conversion/canceled",
            "/conversion/executed");

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(BigDecimal.class, new BigDecimalPropertyEditor());
    }

    @ModelAttribute("user")
    public EmployeePrincipalDto user(@AuthenticationPrincipal EmployeePrincipalDto user) {
        return user;
    }

    @ModelAttribute("error")
    public String error(@RequestParam(value = "error", required = false) String error) {
        return error;
    }

    @ModelAttribute("sidebarItems")
    public List<SecuritySidebar> sidebar(
            HttpServletRequest request,
            @AuthenticationPrincipal EmployeePrincipalDto employee
    ) {
        if (Objects.isNull(employee) || Objects.isNull(employee.getSidebars())) {
            return new ArrayList<>();
        }
        return employee.getSidebars()
                .stream()
                .filter(x ->
                        (URLS.contains(request.getRequestURI()) && request.getRequestURI().startsWith(x.getUriPattern()))
                )
                .collect(Collectors.toList());
    }
}
