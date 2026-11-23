package kg.addtech.brokersclient.service.inputoutput;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.assembler.datatable.inputoutput.InputResourceAssembler;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.entity.inputoutput.QInput;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.form.inputoutput.EditInputForm;
import kg.addtech.brokersclient.form.inputoutput.InputForm;
import kg.addtech.brokersclient.repository.inputoutput.InputRepository;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.resource.datatable.inputoutput.InputResource;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Сервис для управления операциями ввода средств (банковские переводы).
 * Обеспечивает создание, редактирование и управление статусами заявок на ввод.
 */
@Component
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class InputService implements InputOutputService<Input, InputForm> {

    InputRepository repository;
    CommonReferenceService referenceService;
    HistoryService historyService;
    InputResourceAssembler inputResourceAssembler;

    /**
     * Создаёт новую заявку на ввод средств.
     *
     * @param form     форма с данными ввода
     * @param employee сотрудник, создающий заявку
     * @return созданная заявка на ввод
     */
    @Override
    public Input create(InputForm form, Employee employee) {
        Input entity = new Input();
        entity.setContractNumber(Objects.toString(employee.getContractNumber(), ""));
        entity.setBill(Objects.toString(employee.getPersonalAccountNumber(), ""));
        entity.setSum(form.getSumAmount());
        entity.setCurrency(form.getCurrency());
        entity.setBrokerBankRequisites(form.getBankRequisites());
        entity.setComment(form.getComment());
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "NEW"));
        entity.setType(ActionType.INPUT);
        entity.setHistory(historyService.input(entity, employee));
        return repository.save(entity);
    }

    /**
     * Редактирует заявку на ввод и устанавливает статус CONFIRMED.
     *
     * @param form   форма с новыми данными
     * @param entity заявка для редактирования
     * @return обновлённая заявка
     */
    @Override
    public Input edit(InputForm form, Input entity) {
        EditInputForm editForm = (EditInputForm) form;
        entity.setContractNumber(form.getContractNumber());
        entity.setBill(form.getBill());
        entity.setSum(form.getSumAmount());
        entity.setCurrency(form.getCurrency());
        entity.setBrokerBankRequisites(editForm.getBankRequisites());
        entity.setComment(form.getComment());
        entity.setType(ActionType.INPUT);
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "CONFIRMED"));
        return repository.save(entity);
    }

    /**
     * Возвращает таблицу новых заявок на ввод.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с заявками
     */
    public TableResource<InputResource> findAll(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("NEW"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return inputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу отменённых заявок на ввод.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с отменёнными заявками
     */
    public TableResource<InputResource> findCanceled(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CANCELED"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return inputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу подтверждённых заявок на ввод.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с подтверждёнными заявками
     */
    public TableResource<InputResource> findConfirmed(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CONFIRMED"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return inputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу заявок, отменённых клиентом.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с заявками
     */
    public TableResource<InputResource> findCanceledByClient(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CANCELED_BY_CLIENT"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return inputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу заявок, подтверждённых клиентом.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с заявками
     */
    public TableResource<InputResource> findConfirmedByClient(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CONFIRMED_BY_CLIENT"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return inputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу исполненных заявок на ввод.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с исполненными заявками
     */
    public TableResource<InputResource> findExecuted(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("EXECUTED"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return inputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Отменяет заявку на ввод.
     *
     * @param entity заявка для отмены
     */
    public void cancel(Input entity) {
        historyService.cancel(entity.getHistory());
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "CANCELED"));
        repository.save(entity);
    }

    /**
     * Исполняет заявку на ввод.
     * Зачисляет средства на счёт клиента.
     *
     * @param entity заявка для исполнения
     */
    public void execute(Input entity) {
        historyService.execute(entity.getHistory().setSum(entity.getSum()));
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "EXECUTED"));
        repository.save(entity);
    }

    /**
     * Возвращает количество новых заявок на ввод.
     *
     * @param predicate условие фильтрации
     * @param principal текущий пользователь
     * @return количество заявок
     */
    public Long findAllCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("NEW"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает общее количество заявок на ввод.
     *
     * @param principal текущий пользователь
     * @return количество заявок
     */
    public Long findAllCount(EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder();
        QInput qInput = QInput.input;
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество подтверждённых заявок.
     *
     * @param predicate условие фильтрации
     * @param principal текущий пользователь
     * @return количество заявок
     */
    public Long confirmedCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CONFIRMED"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество исполненных заявок.
     *
     * @param predicate условие фильтрации
     * @param principal текущий пользователь
     * @return количество заявок
     */
    public Long executedCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("EXECUTED"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество отменённых заявок.
     *
     * @param predicate условие фильтрации
     * @param principal текущий пользователь
     * @return количество заявок
     */
    public Long canceledCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CANCELED"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество заявок, отменённых клиентом.
     *
     * @param predicate условие фильтрации
     * @param principal текущий пользователь
     * @return количество заявок
     */
    public Long canceledCountByClient(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CANCELED_BY_CLIENT"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество заявок, подтверждённых клиентом.
     *
     * @param predicate условие фильтрации
     * @param principal текущий пользователь
     * @return количество заявок
     */
    public Long confirmedCountByClient(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CONFIRMED_BY_CLIENT"));
        builder.and(qInput.type.eq(ActionType.INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Подтверждает заявку клиентом.
     *
     * @param entity заявка для подтверждения
     */
    public void confirmByClient(Input entity) {
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "CONFIRMED_BY_CLIENT"));
        repository.save(entity);
    }

    /**
     * Отменяет заявку клиентом.
     *
     * @param entity заявка для отмены
     */
    public void cancelByClient(Input entity) {
        historyService.cancel(entity.getHistory());
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "CANCELED_BY_CLIENT"));
        repository.save(entity);
    }
}
