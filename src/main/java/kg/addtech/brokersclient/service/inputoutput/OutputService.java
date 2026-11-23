package kg.addtech.brokersclient.service.inputoutput;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.assembler.datatable.inputoutput.OutputResourceAssembler;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.History;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.entity.inputoutput.QOutput;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.form.inputoutput.EditOutputForm;
import kg.addtech.brokersclient.form.inputoutput.OutputForm;
import kg.addtech.brokersclient.repository.inputoutput.OutputRepository;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.resource.datatable.inputoutput.OutputResource;
import kg.addtech.brokersclient.service.AttachmentService;
import kg.addtech.brokersclient.service.CommissionService;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * Сервис для управления операциями вывода средств (банковские переводы).
 * Обеспечивает создание, редактирование и управление статусами заявок на вывод.
 */
@Component
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class OutputService implements InputOutputService<Output, OutputForm> {

    OutputRepository repository;
    AttachmentService attachmentService;
    CommonReferenceService referenceService;
    HistoryService historyService;
    CommissionService commissionService;
    OutputResourceAssembler outputResourceAssembler;

    /**
     * Создаёт новую заявку на вывод средств.
     *
     * @param form     форма с данными вывода
     * @param employee сотрудник, создающий заявку
     * @return созданная заявка на вывод
     */
    @Override
    public Output create(OutputForm form, Employee employee) {
        Output entity = new Output();
        entity.setContractNumber(Objects.toString(employee.getContractNumber(), ""));
        entity.setBill(Objects.toString(employee.getPersonalAccountNumber(), ""));
        entity.setSum(form.getSumAmount());
        entity.setBrokerageCommission(form.getBrokerageCommissionAmount());
        entity.setTotalSum(form.getTotalSumAmount());
        entity.setCurrency(form.getCurrency());
        entity.setBrokerBankRequisites(form.getBankRequisites());
        entity.setBankRequisites(form.getClientBankRequisites());
        entity.setAttachment(attachmentService.create(form.getAttachmentForm()));
        entity.setComment(form.getComment());
        entity.setType(ActionType.OUTPUT);
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "NEW"));
        entity.setHistory(historyService.output(entity, employee));
        return repository.save(entity);
    }

    /**
     * Редактирует заявку на вывод и устанавливает статус CONFIRMED.
     * Также создаёт записи о комиссиях.
     *
     * @param form   форма с новыми данными
     * @param entity заявка для редактирования
     * @return обновлённая заявка
     */
    @Override
    @Transactional
    public Output edit(OutputForm form, Output entity) {
        EditOutputForm editForm = (EditOutputForm) form;
        entity.setContractNumber(form.getContractNumber());
        entity.setBill(form.getBill());
        entity.setSum(form.getSumAmount());
        entity.setBrokerageCommission(form.getBrokerageCommissionAmount());
        entity.setTotalSum(form.getTotalSumAmount());
        entity.setCurrency(form.getCurrency());
        entity.setBrokerBankRequisites(form.getBankRequisites());
        entity.setBankRequisites(form.getClientBankRequisites());
        entity.setComment(form.getComment());
        entity.setType(ActionType.OUTPUT);
        entity.setTotalCommission(form.getTotalCommissionAmount());
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "CONFIRMED"));
        entity.setOtherCommission(form.getOtherCommissionAmount());
        entity.getHistory().setBrokerBankRequisites(form.getBankRequisites());
        historyService.save(entity.getHistory());
        commissionService.create(entity, editForm.getCommissionForms());
        return repository.save(entity);
    }

    /**
     * Возвращает таблицу новых заявок на вывод.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с заявками
     */
    public TableResource<OutputResource> findAll(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("NEW"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return outputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу отменённых заявок на вывод.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с отменёнными заявками
     */
    public TableResource<OutputResource> findCanceled(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CANCELED"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return outputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу подтверждённых заявок на вывод.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с подтверждёнными заявками
     */
    public TableResource<OutputResource> findConfirmed(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CONFIRMED"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return outputResourceAssembler.toTableResource(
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
    public TableResource<OutputResource> findCanceledByClient(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CANCELED_BY_CLIENT"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return outputResourceAssembler.toTableResource(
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
    public TableResource<OutputResource> findConfirmedByClient(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CONFIRMED_BY_CLIENT"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return outputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу исполненных заявок на вывод.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с исполненными заявками
     */
    public TableResource<OutputResource> findExecuted(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("EXECUTED"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return outputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Отменяет заявку на вывод.
     *
     * @param entity заявка для отмены
     */
    @Transactional
    public void cancel(Output entity) {
        History history = historyService.cancel(entity.getHistory());
        entity.setHistory(history);
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "CANCELED"));
        repository.save(entity);
    }

    /**
     * Исполняет заявку на вывод.
     * Списывает средства со счёта клиента.
     *
     * @param entity заявка для исполнения
     */
    public void execute(Output entity) {
        historyService.execute(entity.getHistory().setSum(entity.getSum().negate()));
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "EXECUTED"));
        repository.save(entity);
    }

    /**
     * Возвращает количество новых заявок на вывод.
     *
     * @param predicate условие фильтрации
     * @param principal текущий пользователь
     * @return количество заявок
     */
    public Long findNewCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("NEW"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает общее количество заявок на вывод.
     *
     * @param predicate условие фильтрации
     * @param principal текущий пользователь
     * @return количество заявок
     */
    public Long findAllCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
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
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CONFIRMED"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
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
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("EXECUTED"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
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
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CANCELED"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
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
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CANCELED_BY_CLIENT"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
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
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CONFIRMED_BY_CLIENT"));
        builder.and(qOutput.type.eq(ActionType.OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Подтверждает заявку клиентом.
     *
     * @param entity заявка для подтверждения
     */
    public void confirmByClient(Output entity) {
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "CONFIRMED_BY_CLIENT"));
        repository.save(entity);
    }

    /**
     * Отменяет заявку клиентом.
     *
     * @param entity заявка для отмены
     */
    @Transactional
    public void cancelByClient(Output entity) {
        History history = historyService.cancel(entity.getHistory());
        entity.setHistory(history);
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "CANCELED_BY_CLIENT"));
        repository.save(entity);
    }
}
