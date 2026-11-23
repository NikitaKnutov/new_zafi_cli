package kg.addtech.brokersclient.service.crud;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.entity.base.BaseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import jakarta.validation.constraints.NotNull;

/**
 * Абстрактная реализация CRUD-сервиса с поддержкой форм.
 * Предоставляет базовые операции поиска, сохранения и удаления сущностей.
 *
 * @param <F> тип формы для ввода данных
 * @param <E> тип сущности, расширяющей {@link BaseEntity}
 */
public abstract class AbstractCrudService<F, E extends BaseEntity> implements FormCrudService<F, E> {

    protected final JpaRepository<E, Long> repository;
    protected final QuerydslPredicateExecutor<E> predicateExecutor;

    /**
     * Создаёт экземпляр сервиса с указанными репозиториями.
     *
     * @param repository         JPA-репозиторий для работы с сущностями
     * @param predicateExecutor  исполнитель Querydsl-предикатов для фильтрации
     */
    public AbstractCrudService(
            JpaRepository<E, Long> repository,
            QuerydslPredicateExecutor<E> predicateExecutor
    ) {
        this.repository = repository;
        this.predicateExecutor = predicateExecutor;
    }

    /**
     * {@inheritDoc}
     */
    @NotNull
    @Override
    public Page<E> findAll(Predicate predicate, @NotNull Pageable pageable) {
        return predicateExecutor.findAll(predicate, pageable);
    }

    /**
     * {@inheritDoc}
     */
    @NotNull
    @Override
    public E save(@NotNull E e) {
        return repository.save(e);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(@NotNull E e) {
        repository.delete(e);
    }

}
