package kg.addtech.brokersclient.service.crud;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.base.BaseEntity;
import kg.addtech.brokersclient.exception.NotImplementedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import jakarta.validation.constraints.NotNull;

/**
 * Базовый интерфейс CRUD-операций для сущностей.
 *
 * @param <E> тип сущности, расширяющей {@link BaseEntity}
 */
public interface CrudService<E extends BaseEntity> {

    /**
     * Возвращает страницу сущностей по заданному предикату.
     *
     * @param predicate условие фильтрации
     * @param pageable  параметры пагинации
     * @return страница сущностей
     */
    @NotNull
    Page<E> findAll(
            Predicate predicate,
            @NotNull Pageable pageable
    );

    /**
     * Возвращает страницу сущностей с учётом прав доступа сотрудника.
     *
     * @param predicate условие фильтрации
     * @param pageable  параметры пагинации
     * @param employee  сотрудник для проверки прав доступа
     * @return страница сущностей
     * @throws NotImplementedException если метод не реализован
     */
    @NotNull
    default Page<E> findAll(
            Predicate predicate,
            @NotNull Pageable pageable,
            @NotNull Employee employee
    ) {
        throw new NotImplementedException();
    }

    /**
     * Сохраняет сущность в базе данных.
     *
     * @param e сущность для сохранения
     * @return сохранённая сущность
     */
    @NotNull
    E save(
            @NotNull E e
    );

    /**
     * Удаляет сущность из базы данных.
     *
     * @param e сущность для удаления
     */
    void delete(
            @NotNull E e
    );
}
