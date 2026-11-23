package kg.addtech.brokersclient.service.crud;

import kg.addtech.brokersclient.entity.base.BaseEntity;

import jakarta.validation.constraints.NotNull;

/**
 * Интерфейс CRUD-операций с поддержкой форм.
 * Расширяет базовый {@link CrudService}, добавляя методы создания и обновления через формы.
 *
 * @param <F> тип формы для ввода данных
 * @param <E> тип сущности, расширяющей {@link BaseEntity}
 */
public interface FormCrudService<F, E extends BaseEntity> extends CrudService<E> {

    /**
     * Создаёт новую сущность на основе данных формы.
     *
     * @param f форма с данными для создания
     * @return созданная сущность
     */
    E create(
            @NotNull F f
    );

    /**
     * Обновляет существующую сущность данными из формы.
     *
     * @param f форма с новыми данными
     * @param e сущность для обновления
     * @return обновлённая сущность
     */
    E update(
            @NotNull F f,
            @NotNull E e
    );

}
