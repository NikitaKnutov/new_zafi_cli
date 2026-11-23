package kg.addtech.brokersclient.service.employee;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.assembler.datatable.EmployeeResourceAssembler;
import kg.addtech.brokersclient.configuration.Constants;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.QEmployee;
import kg.addtech.brokersclient.form.employee.ChangePasswordForm;
import kg.addtech.brokersclient.form.employee.EmployeeForm;
import kg.addtech.brokersclient.form.employee.UpdatePasswordForm;
import kg.addtech.brokersclient.repository.EmployeeRepository;
import kg.addtech.brokersclient.resource.EmployeeViewResource;
import kg.addtech.brokersclient.resource.datatable.EmployeeResource;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.service.AttachmentService;
import kg.addtech.brokersclient.service.crud.AbstractCrudService;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import kg.addtech.brokersclient.service.security.SecurityRoleService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Сервис для управления сотрудниками (пользователями системы).
 * Обеспечивает регистрацию, обновление профиля, управление паролями и статусами.
 */
@Service
public class EmployeeService extends AbstractCrudService<EmployeeForm, Employee> {

    private final PasswordEncoder passwordEncoder;
    private final EmployeeRepository employeeRepository;
    private final CommonReferenceService commonReferenceService;
    private final SecurityRoleService securityRoleService;
    private final AttachmentService attachmentService;
    private final EmployeeResourceAssembler employeeResourceAssembler;

    /**
     * Создаёт экземпляр сервиса сотрудников.
     *
     * @param passwordEncoder           кодировщик паролей
     * @param employeeRepository        репозиторий сотрудников
     * @param commonReferenceService    сервис справочников
     * @param securityRoleService       сервис ролей безопасности
     * @param attachmentService         сервис вложений
     * @param employeeResourceAssembler ассемблер ресурсов сотрудников
     */
    public EmployeeService(
            PasswordEncoder passwordEncoder,
            EmployeeRepository employeeRepository,
            CommonReferenceService commonReferenceService,
            SecurityRoleService securityRoleService,
            AttachmentService attachmentService,
            EmployeeResourceAssembler employeeResourceAssembler) {
        super(employeeRepository, employeeRepository);
        this.passwordEncoder = passwordEncoder;
        this.employeeRepository = employeeRepository;
        this.commonReferenceService = commonReferenceService;
        this.securityRoleService = securityRoleService;
        this.attachmentService = attachmentService;
        this.employeeResourceAssembler = employeeResourceAssembler;
    }

    /**
     * Возвращает страницу сотрудников, исключая администраторов.
     *
     * @param predicate условие фильтрации
     * @param pageable  параметры пагинации
     * @param employee  текущий сотрудник
     * @return страница сотрудников
     */
    @NotNull
    public Page<Employee> findAll(Predicate predicate, @NotNull Pageable pageable, @NotNull Employee employee) {
        return findAll(predicate, pageable, employee, null);
    }

    @NotNull
    public Page<Employee> findAll(Predicate predicate, @NotNull Pageable pageable, @NotNull Employee employee, String query) {
        BooleanBuilder builder = new BooleanBuilder();
        QEmployee root = QEmployee.employee;
        if (predicate != null) {
            builder.and(predicate);
        }
        builder.and(root.role.code.eq("ROLE_ADMIN").not());
        if (query != null && !query.isBlank()) {
            String search = query.trim();
            builder.and(root.email.containsIgnoreCase(search).or(root.fullName.containsIgnoreCase(search)));
        }
        return findAll(builder.getValue(), pageable);
    }

    /**
     * Возвращает таблицу сотрудников, исключая администраторов.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с сотрудниками
     */
    @Transactional(readOnly = true)
    public TableResource<EmployeeResource> findAllAsTable(
            Predicate predicate,
            TableRequestData requestData,
            EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QEmployee root = QEmployee.employee;
        builder.and(root.role.code.eq("ROLE_ADMIN").not());
        Page<Employee> page = findAll(builder.getValue(), requestData.getPageable());
        return employeeResourceAssembler.toTableResource(page, requestData);
    }

    /**
     * Возвращает ресурс просмотра сотрудника по идентификатору.
     *
     * @param id идентификатор сотрудника
     * @return ресурс просмотра сотрудника
     * @throws EntityNotFoundException если сотрудник не найден
     */
    @Transactional(readOnly = true)
    public EmployeeViewResource getById(Long id) {
        Employee employee = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + id));
        return new EmployeeViewResource(employee);
    }

    /**
     * Находит сотрудника по идентификатору.
     *
     * @param id идентификатор сотрудника
     * @return сотрудник
     * @throws EntityNotFoundException если сотрудник не найден
     */
    @Transactional(readOnly = true)
    public Employee findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + id));
    }

    /**
     * Создаёт нового сотрудника (регистрация).
     * Устанавливает роль ROLE_CLIENT и начальный статус.
     *
     * @param form форма с данными сотрудника
     * @return созданный сотрудник
     */
    @NotNull
    @Override
    public Employee create(
            @NotNull EmployeeForm form
    ) {
        Employee employee = new Employee();
        employee.setEmail(form.getEmail());
        employee.setPhone(form.getPhone());
        employee.setPassword(form.getPassword());
        employee.setPhysical(form.isPhysical());
        employee.setFullName(form.getFullName());
        employee.setContractNumber(form.getContractNumber());
        employee.setPersonalAccountNumber(form.getPersonalAccountNumber());
        employee.setStatus(commonReferenceService.findByTypeIdAndCode(1L, "1"));
        employee.setPassword(passwordEncoder.encode(form.getPassword()));
        employee.setRole(securityRoleService.findRoleByCode("ROLE_CLIENT"));
        employee.setEnabled(true);
        if (Objects.nonNull(form.getAnketaForm().getFile()) && !form.getAnketaForm().getFile().isEmpty())
            employee.setAnketa(attachmentService.create(form.getAnketaForm()));
        employee.setPasswordExpirationTime(LocalDateTime.now());
        return save(employee);
    }

    /**
     * Обновляет данные сотрудника.
     *
     * @param form     форма с новыми данными
     * @param employee сотрудник для обновления
     * @return обновлённый сотрудник
     */
    @NotNull
    @Override
    public Employee update(
            @NotNull EmployeeForm form,
            @NotNull Employee employee
    ) {
        employee.setEmail(form.getEmail());
        employee.setPhone(form.getPhone());
        employee.setPhysical(form.isPhysical());
        employee.setFullName(form.getFullName());
        employee.setContractNumber(form.getContractNumber());
        employee.setPersonalAccountNumber(form.getPersonalAccountNumber());
        employee.setPassword(passwordEncoder.encode(form.getPassword()));
        employee.setEnabled(true);
        employee.setPasswordExpirationTime(LocalDateTime.now());
        return save(employee);
    }

    /**
     * Обновляет пароль и продлевает срок его действия.
     * Используется при принудительной смене пароля.
     *
     * @param form     форма с новым паролем
     * @param employee сотрудник
     */
    public void updatePasswordAndExtendExpirationTime(
            @NotNull UpdatePasswordForm form,
            @NotNull Employee employee
    ) {
        employee.setPassword(passwordEncoder.encode(form.getNewPassword()));
        employee.setPasswordExpirationTime(LocalDateTime.now().plusDays(Constants.PASSWORD_EXPIRATION_DAY_COUNT));
        save(employee);
    }

    /**
     * Изменяет пароль сотрудника.
     *
     * @param form     форма с текущим и новым паролем
     * @param employee сотрудник
     */
    public void changePassword(
            @NotNull ChangePasswordForm form,
            @NotNull Employee employee
    ) {
        employee.setPassword(passwordEncoder.encode(form.getNewPassword()));
        employee.setPasswordExpirationTime(LocalDateTime.now());
        employee.setEnabled(true);
        save(employee);
    }

    /**
     * Деактивирует сотрудника.
     * Устанавливает статус "Неактивен".
     *
     * @param employee сотрудник для деактивации
     */
    public void deactivate(Employee employee) {
        employeeRepository.save(
                employee.setStatus(
                        commonReferenceService.findByTypeIdAndCode(1L, "3")
                ));
    }

    /**
     * Активирует сотрудника.
     * Устанавливает статус "Активен".
     *
     * @param employee сотрудник для активации
     */
    public void activate(Employee employee) {
        employeeRepository.save(
                employee.setStatus(
                        commonReferenceService.findByTypeIdAndCode(1L, "2")
                ));
    }

    /**
     * Находит сотрудника по email.
     *
     * @param email адрес электронной почты
     * @return сотрудник или {@code null}, если не найден
     */
    public Employee findByEmail(String email) {
        return employeeRepository.findByEmail(email);
    }

    /**
     * Находит сотрудника по email или номеру телефона.
     *
     * @param emailOrPhone email или номер телефона
     * @return сотрудник или {@code null}, если не найден
     */
    public Employee findByEmailOrPhone(String emailOrPhone) {
        return employeeRepository.findByEmailOrPhone(emailOrPhone, emailOrPhone);
    }

    /**
     * Находит сотрудника по номеру телефона.
     *
     * @param phone номер телефона
     * @return сотрудник или {@code null}, если не найден
     */
    public Employee findByPhone(String phone) {
        return employeeRepository.findByPhone(phone);
    }

}
