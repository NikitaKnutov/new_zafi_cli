package kg.addtech.brokersclient.service.requisites;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Интерфейс сервиса для работы с реквизитами.
 *
 * @param <T> тип реквизитов (BankRequisites или CryptoRequisites)
 * @param <F> тип формы для создания/редактирования
 */
public interface RequisitesService<T, F> {

    /**
     * Создаёт новые реквизиты для сотрудника.
     *
     * @param form     форма с данными реквизитов
     * @param employee сотрудник-владелец
     * @return созданные реквизиты
     */
    T create(F form, Employee employee);

    /**
     * Возвращает реквизиты, созданные указанным сотрудником.
     *
     * @param employee сотрудник-владелец
     * @return список реквизитов
     */
    List<T> getByUser(Employee employee);

    /**
     * Возвращает страницу реквизитов сотрудника.
     *
     * @param predicate условие фильтрации
     * @param pageable  параметры пагинации
     * @param employee  сотрудник-владелец
     * @return страница реквизитов
     */
    Page<T> findAll(Predicate predicate, Pageable pageable, Employee employee);

    /**
     * Возвращает страницу реквизитов брокера (администратора).
     *
     * @param predicate условие фильтрации
     * @param pageable  параметры пагинации
     * @param employee  сотрудник для контекста
     * @return страница реквизитов брокера
     */
    Page<T> brokersRequisites(Predicate predicate, Pageable pageable, Employee employee);

}
