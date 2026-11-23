package kg.addtech.brokersclient.service.inputoutput;

import kg.addtech.brokersclient.entity.Employee;

/**
 * Интерфейс сервиса для операций ввода/вывода средств.
 *
 * @param <E> тип сущности (Input или Output)
 * @param <F> тип формы для создания/редактирования
 */
public interface InputOutputService<E, F> {

    /**
     * Создаёт новую операцию ввода/вывода.
     *
     * @param form     форма с данными операции
     * @param employee сотрудник, выполняющий операцию
     * @return созданная сущность
     */
    E create(F form, Employee employee);

    /**
     * Редактирует существующую операцию.
     *
     * @param form   форма с новыми данными
     * @param entity сущность для редактирования
     * @return обновлённая сущность
     */
    E edit(F form, E entity);
}
