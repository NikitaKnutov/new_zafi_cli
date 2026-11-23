package kg.addtech.brokersclient.service.security;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.entity.security.SecuritySidebar;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Реализация сервиса загрузки пользователей Spring Security.
 * Загружает данные пользователя для аутентификации и авторизации.
 */
@Service
@Transactional
public class AppUserDetailsService implements UserDetailsService {

    private final EmployeeService employeeService;
    private CommonReference status;
    private final CommonReferenceService commonReferenceService;

    /**
     * Создаёт экземпляр сервиса.
     *
     * @param employeeService        сервис сотрудников
     * @param commonReferenceService сервис справочников
     */
    @Autowired
    public AppUserDetailsService(
            EmployeeService employeeService,
            CommonReferenceService commonReferenceService) {
        this.employeeService = employeeService;
        this.commonReferenceService = commonReferenceService;
    }

    /**
     * Загружает пользователя по имени (email или телефон).
     *
     * @param username имя пользователя (email или телефон)
     * @return данные пользователя для Spring Security
     * @throws UsernameNotFoundException если пользователь не найден
     * @throws DisabledException         если пользователь не активен
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException, DisabledException {
        Employee employee = employeeService.findByEmailOrPhone(username);

        if (employee == null)
            throw new UsernameNotFoundException(String.format("Employee with login %s not found", username));

        if (!employee.getStatus().equals(status))
            throw new DisabledException(String.format("Пользователь не активен %s", username));

        // Defensive copy — avoids dirty-flush of the @ManyToMany persistent collection
        Set<SecurityRole> roles = new HashSet<>(employee.getRoles());
        roles.add(employee.getRole());

        Collection<GrantedAuthority> authorities = roles.stream()
                .map(SecurityRole::getCode)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        List<SecuritySidebar> sidebars = roles.stream()
                .flatMap(r -> r.getSidebars().stream())
                .distinct()
                .sorted(Comparator.comparingInt(SecuritySidebar::getPosition))
                .collect(Collectors.toList());

        return EmployeePrincipalDto.builder()
                .id(employee.getId())
                .email(employee.getEmail())
                .fullName(employee.getFullName())
                .phone(employee.getPhone())
                .password(employee.getPassword())
                .enabled(employee.isEnabled())
                .authorities(authorities)
                .sidebars(sidebars)
                .build();
    }

    /**
     * Инициализирует сервис после создания.
     * Загружает справочник статуса "Активен".
     */
    @PostConstruct
    public void init() {
        status = commonReferenceService.findByTypeIdAndCode(1L, "2");
    }


}