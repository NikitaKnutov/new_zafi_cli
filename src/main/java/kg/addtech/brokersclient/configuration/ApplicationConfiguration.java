package kg.addtech.brokersclient.configuration;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.repository.EmployeeRepository;
import kg.addtech.brokersclient.storage.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@Configuration
@EnableMethodSecurity(securedEnabled = true)
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class ApplicationConfiguration {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(8);
    }

    @Bean
    public AuditorAware<Employee> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.empty();
            }
            Object principal = authentication.getPrincipal();
            if (principal instanceof EmployeePrincipalDto) {
                EmployeePrincipalDto dto = (EmployeePrincipalDto) principal;
                return employeeRepository.findById(dto.getId());
            }
            // Fallback: integration tests may put the Employee entity directly
            // into the SecurityContext via UsernamePasswordAuthenticationToken.
            if (principal instanceof Employee) {
                return Optional.of((Employee) principal);
            }
            return Optional.empty();
        };
    }

    @Bean
    ApplicationRunner init(StorageService storageService) {
        return (args) -> storageService.init();
    }

}
