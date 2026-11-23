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
import kg.addtech.brokersclient.form.inputoutput.CryptoOutputForm;
import kg.addtech.brokersclient.repository.inputoutput.OutputRepository;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.resource.datatable.inputoutput.OutputResource;
import kg.addtech.brokersclient.service.AttachmentService;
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
 * Сервис для управления операциями криптовалютного вывода.
 * Обеспечивает создание, редактирование и управление статусами заявок на криптовалютный вывод.
 */
@Component
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CryptoOutputService implements InputOutputService<Output, CryptoOutputForm> {

    OutputRepository repository;
    AttachmentService attachmentService;
    CommonReferenceService referenceService;
    HistoryService historyService;
    OutputResourceAssembler outputResourceAssembler;

    /**
     * Создаёт новую заявку на криптовалютный вывод.
     *
     * @param form     форма с данными вывода
     * @param employee сотрудник, создающий заявку
     * @return созданная заявка
     */
    @Override
    public Output create(CryptoOutputForm form, Employee employee) {
        Output entity = new Output();
        entity.setContractNumber(Objects.toString(employee.getContractNumber(), ""));
        entity.setBill(Objects.toString(employee.getPersonalAccountNumber(), ""));
        entity.setSum(form.getSumAmount());
        entity.setBrokerageCommission(form.getBrokerageCommissionAmount());
        entity.setTotalSum(form.getTotalSumAmount());
        entity.setCurrency(form.getCurrency());
        entity.setPurseRequisites(form.getClientPurse());
        entity.setBrokerPurseRequisites(form.getPurse());
        entity.setAttachment(attachmentService.create(form.getAttachmentForm()));
        entity.setComment(form.getComment());
        entity.setType(ActionType.CRYPTO_OUTPUT);
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "NEW"));
        entity.setHistory(historyService.cryptoOutput(entity, employee));
        return repository.save(entity);
    }

    /**
     * Редактирует заявку на криптовалютный вывод.
     *
     * @param form   форма с новыми данными
     * @param entity заявка для редактирования
     * @return обновлённая заявка
     */
    @Override
    public Output edit(CryptoOutputForm form, Output entity) {
        entity.setContractNumber(form.getContractNumber());
        entity.setBill(form.getBill());
        entity.setSum(form.getSumAmount());
        entity.setBrokerageCommission(form.getBrokerageCommissionAmount());
        entity.setTotalSum(form.getTotalSumAmount());
        entity.setCurrency(form.getCurrency());
        entity.setPurseRequisites(form.getClientPurse());
        entity.setBrokerPurseRequisites(form.getPurse());
        entity.setComment(form.getComment());
        entity.setType(ActionType.CRYPTO_OUTPUT);
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "CONFIRMED"));
        entity.setOtherCommission(form.getOtherCommissionAmount());
        entity.getHistory().setPurseRequisites(form.getClientPurse());
        entity.getHistory().setBrokerPurseRequisites(form.getPurse());
        historyService.save(entity.getHistory());
        return repository.save(entity);
    }

    /**
     * Возвращает таблицу новых заявок на криптовалютный вывод.
     */
    public TableResource<OutputResource> findAll(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("NEW"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return outputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу отменённых заявок.
     */
    public TableResource<OutputResource> findCanceled(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CANCELED"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return outputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу подтверждённых заявок.
     */
    public TableResource<OutputResource> findConfirmed(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CONFIRMED"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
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
     */
    public TableResource<OutputResource> findCanceledByClient(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CANCELED_BY_CLIENT"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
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
     */
    public TableResource<OutputResource> findConfirmedByClient(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CONFIRMED_BY_CLIENT"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return outputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает таблицу исполненных заявок.
     */
    public TableResource<OutputResource> findExecuted(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("EXECUTED"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return outputResourceAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }


    /**
     * Отменяет заявку на криптовалютный вывод.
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
     * Исполняет заявку на криптовалютный вывод.
     *
     * @param entity заявка для исполнения
     */
    public void execute(Output entity) {
        historyService.execute(entity.getHistory().setSum(entity.getSum().negate()));
        entity.setStatus(referenceService.findByTypeIdAndCode(1L, "EXECUTED"));
        repository.save(entity);
    }

    /**
     * Возвращает общее количество криптовалютных заявок на вывод.
     */
    public Long findAllCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество новых заявок.
     */
    public Long findNewCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("NEW"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество подтверждённых заявок.
     */
    public Long confirmedCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CONFIRMED"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество исполненных заявок.
     */
    public Long executedCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("EXECUTED"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество отменённых заявок.
     */
    public Long canceledCount(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CANCELED"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }


    /**
     * Возвращает количество заявок, отменённых клиентом.
     */
    public Long canceledCountByClient(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CANCELED_BY_CLIENT"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(qOutput.createdBy.id.eq(principal.getId()));
        }
        return repository.count(builder.getValue());
    }

    /**
     * Возвращает количество заявок, подтверждённых клиентом.
     */
    public Long confirmedCountByClient(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QOutput qOutput = QOutput.output;
        builder.and(qOutput.status.code.eq("CONFIRMED_BY_CLIENT"));
        builder.and(qOutput.type.eq(ActionType.CRYPTO_OUTPUT));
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
