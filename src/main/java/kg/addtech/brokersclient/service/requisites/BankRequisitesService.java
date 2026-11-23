package kg.addtech.brokersclient.service.requisites;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.assembler.datatable.requisites.BankRequisitesAssembler;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.QBankRequisites;
import kg.addtech.brokersclient.form.requisites.BankRequisitesForm;
import kg.addtech.brokersclient.repository.requisites.BankRequisitesRepository;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.resource.datatable.requisites.BankRequisitesResource;
import kg.addtech.brokersclient.table.core.TableRequestData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Сервис для управления банковскими реквизитами.
 * Обеспечивает CRUD-операции для банковских счетов клиентов и брокера.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class BankRequisitesService implements RequisitesService<BankRequisites, BankRequisitesForm> {

    BankRequisitesRepository repository;
    BankRequisitesAssembler bankRequisitesAssembler;

    /**
     * {@inheritDoc}
     */
    @Override
    public BankRequisites create(BankRequisitesForm form, Employee employee) {
        BankRequisites entity = new BankRequisites();
        entity.setCurrentAccount(form.getCurrentAccount());
        entity.setCurrency(Optional.ofNullable(form.getCurrency()).orElse(Collections.emptySet()));
        entity.setBiq(form.getBiq());
        entity.setBankName(form.getBankName());
        entity.setSwiftCode(form.getSwiftCode());
        entity.setCountry(form.getCountry());
        entity.setCity(form.getCity());
        entity.setStreet(form.getStreet());
        entity.setPostCode(form.getPostCode());
        entity.setBuilding(form.getBuilding());
        entity.setOffice(form.getOffice());
        entity.setStatus(form.getStatus());
        entity.setComment(form.getComment());
        return repository.save(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<BankRequisites> getByUser(Employee employee) {
        return repository.findAllByCreatedById(employee.getId());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<BankRequisites> findAll(Predicate predicate, Pageable pageable, Employee employee) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QBankRequisites root = QBankRequisites.bankRequisites;
        builder.and(root.createdBy.id.eq(employee.getId()));
        return repository.findAll(builder.getValue(), pageable);
    }

    /**
     * Возвращает таблицу банковских реквизитов для текущего пользователя.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с реквизитами
     */
    public TableResource<BankRequisitesResource> findAll(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QBankRequisites root = QBankRequisites.bankRequisites;
        builder.and(root.createdBy.id.eq(principal.getId()));
        return bankRequisitesAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<BankRequisites> brokersRequisites(Predicate predicate, Pageable pageable, Employee employee) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QBankRequisites root = QBankRequisites.bankRequisites;
        builder.and(root.createdBy.role.code.eq("ROLE_ADMIN"));
        return repository.findAll(builder.getValue(), pageable);
    }

    /**
     * Редактирует существующие банковские реквизиты.
     *
     * @param requisites реквизиты для редактирования
     * @param form       форма с новыми данными
     * @param employee   сотрудник, выполняющий операцию
     * @return обновлённые реквизиты
     */
    public BankRequisites edit(BankRequisites requisites, BankRequisitesForm form, Employee employee) {
        requisites.setCurrentAccount(form.getCurrentAccount());
        requisites.setCurrency(Optional.ofNullable(form.getCurrency()).orElse(Collections.emptySet()));
        requisites.setBiq(form.getBiq());
        requisites.setBankName(form.getBankName());
        requisites.setSwiftCode(form.getSwiftCode());
        requisites.setCountry(form.getCountry());
        requisites.setCity(form.getCity());
        requisites.setStreet(form.getStreet());
        requisites.setPostCode(form.getPostCode());
        requisites.setBuilding(form.getBuilding());
        requisites.setOffice(form.getOffice());
        requisites.setStatus(form.getStatus());
        requisites.setComment(form.getComment());
        return repository.save(requisites);
    }
}
