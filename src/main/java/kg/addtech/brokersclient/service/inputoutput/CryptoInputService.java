package kg.addtech.brokersclient.service.inputoutput;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.assembler.datatable.inputoutput.InputResourceAssembler;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.entity.inputoutput.QInput;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.form.inputoutput.CryptoInputForm;
import kg.addtech.brokersclient.form.inputoutput.EditCryptoInputForm;
import kg.addtech.brokersclient.repository.inputoutput.InputRepository;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.resource.datatable.inputoutput.InputResource;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Сервис для управления операциями криптовалютного ввода.
 * Обеспечивает создание, редактирование и управление статусами заявок на криптовалютный ввод.
 */
@Component
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CryptoInputService implements InputOutputService<Input, CryptoInputForm> {

    InputRepository repository;
    CommonReferenceService referenceService;
    HistoryService historyService;
    InputResourceAssembler inputResourceAssembler;

    /**
     * Создаёт новую заявку на криптовалютный ввод.
     *
     * @param form     форма с данными ввода
     * @param employee сотрудник, создающий заявку
     * @return созданная заявка
     */
    @Override
    public Input create(CryptoInputForm form, Employee employee) {
        Input entity = new Input();
        entity.setContractNumber(Objects.toString(employee.getContractNumber(), ""));
        entity.setBill(Objects.toString(employee.getPersonalAccountNumber(), ""));
        entity.setSum(form.getSumAmount());
        entity.setCurrency(form.getCurrency());
        entity.setBrokerPurseRequisites(form.getPurse());
        entity.setComment(form.getComment());
        entity.setType(ActionType.CRYPTO_INPUT);
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "NEW"));
        entity.setHistory(historyService.cryptoInput(entity, employee));
        return repository.save(entity);
    }

    /**
     * Редактирует заявку на криптовалютный ввод.
     *
     * @param form   форма с новыми данными
     * @param entity заявка для редактирования
     * @return обновлённая заявка
     */
    @Override
    public Input edit(CryptoInputForm form, Input entity) {
        EditCryptoInputForm editForm = (EditCryptoInputForm) form;
        entity.setContractNumber(form.getContractNumber());
        entity.setBill(form.getBill());
        entity.setSum(form.getSumAmount());
        entity.setCurrency(form.getCurrency());
        entity.setBrokerPurseRequisites(editForm.getPurse());
        entity.setComment(form.getComment());
        entity.setType(ActionType.CRYPTO_INPUT);
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "CONFIRMED"));
        return repository.save(entity);
    }


    /**
     * Возвращает таблицу новых заявок на криптовалютный ввод.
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
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return inputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу отменённых заявок.
     */
    public TableResource<InputResource> findCanceled(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CANCELED"));
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return inputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу подтверждённых заявок.
     */
    public TableResource<InputResource> findConfirmed(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CONFIRMED"));
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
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
     */
    public TableResource<InputResource> findCanceledByClient(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CANCELED_BY_CLIENT"));
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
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
     */
    public TableResource<InputResource> findConfirmedByClient(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CONFIRMED_BY_CLIENT"));
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return inputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу исполненных заявок.
     */
    public TableResource<InputResource> findExecuted(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("EXECUTED"));
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return inputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Отменяет заявку на криптовалютный ввод.
     *
     * @param entity заявка для отмены
     */
    public void cancel(Input entity) {
        historyService.cancel(entity.getHistory());
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "CANCELED"));
        repository.save(entity);
    }

    /**
     * Исполняет заявку на криптовалютный ввод.
     *
     * @param entity заявка для исполнения
     */
    public void execute(Input entity) {
        historyService.execute(entity.getHistory().setSum(entity.getSum()));
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "EXECUTED"));
        repository.save(entity);
    }

    /**
     * Возвращает общее количество криптовалютных заявок на ввод.
     */
    public Long findAllCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество новых заявок.
     */
    public Long findNewCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("NEW"));
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество подтверждённых заявок.
     */
    public Long confirmedCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CONFIRMED"));
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество исполненных заявок.
     */
    public Long executedCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("EXECUTED"));
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество отменённых заявок.
     */
    public Long canceledCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CANCELED"));
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }


    /**
     * Возвращает количество заявок, отменённых клиентом.
     */
    public Long canceledCountByClient(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CANCELED_BY_CLIENT"));
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qInput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество заявок, подтверждённых клиентом.
     */
    public Long confirmedCountByClient(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QInput qInput = QInput.input;
        builder.and(qInput.status.code.eq("CONFIRMED_BY_CLIENT"));
        builder.and(qInput.type.eq(ActionType.CRYPTO_INPUT));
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
