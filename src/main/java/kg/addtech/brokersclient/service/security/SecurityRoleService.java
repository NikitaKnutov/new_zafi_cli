package kg.addtech.brokersclient.service.security;

import com.querydsl.core.BooleanBuilder;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.security.QSecurityRole;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.repository.security.SecurityRoleRepository;
import kg.addtech.brokersclient.service.crud.AbstractCrudService;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Сервис для управления ролями безопасности.
 * Обеспечивает CRUD-операции для ролей и получение ролей пользователей.
 */
@Service
public class SecurityRoleService extends AbstractCrudService<SecurityRole, SecurityRole> {

    private final SecurityRoleRepository repository;

    /**
     * Создаёт экземпляр сервиса ролей.
     *
     * @param repository репозиторий ролей
     */
    public SecurityRoleService(
            SecurityRoleRepository repository) {
        super(repository, repository);
        this.repository = repository;
    }

    /**
     * Создаёт новую роль.
     *
     * @param entity роль для создания
     * @return созданная роль
     */
    @NotNull
    @Override
    public SecurityRole create(
            @NotNull SecurityRole entity
    ) {
        return save(entity);
    }

    /**
     * Обновляет существующую роль.
     *
     * @param source роль-источник с новыми данными
     * @param target роль-цель для обновления
     * @return обновлённая роль
     */
    @NotNull
    @Override
    public SecurityRole update(
            @NotNull SecurityRole source,
            @NotNull SecurityRole target
    ) {
        target.setTitle(source.getTitle());
        target.setCode(source.getCode());
        return save(target);
    }

    /**
     * Находит роль по коду.
     *
     * @param code код роли
     * @return роль
     * @throws EntityNotFoundException если роль не найдена
     */
    public SecurityRole findRoleByCode(String code) {
        return Optional.ofNullable(repository.findByCode(code)).orElseThrow(EntityNotFoundException::new);
    }

    /**
     * Возвращает все роли указанного сотрудника.
     *
     * @param employee сотрудник
     * @return множество ролей сотрудника
     */
    public Set<SecurityRole> getAllByEmployee(Employee employee) {
        final QSecurityRole root = QSecurityRole.securityRole;
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(root.in(employee.getRoles()));

        return StreamSupport
                .stream(repository
                        .findAll(Objects.requireNonNull(builder.getValue()))
                        .spliterator(), false)
                .collect(Collectors.toSet());
    }

}
