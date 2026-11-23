package kg.addtech.brokersclient.service.requisites;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.assembler.datatable.requisites.CryptoRequisitesAssembler;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.entity.requisites.QCryptoRequisites;
import kg.addtech.brokersclient.form.requisites.CryptoRequisitesForm;
import kg.addtech.brokersclient.repository.requisites.CryptoRequisitesRepository;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.resource.datatable.requisites.CryptoRequisitesResource;
import kg.addtech.brokersclient.table.core.TableRequestData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Сервис для управления криптовалютными реквизитами.
 * Обеспечивает CRUD-операции для криптовалютных кошельков клиентов и брокера.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CryptoRequisitesService implements RequisitesService<CryptoRequisites, CryptoRequisitesForm> {

    CryptoRequisitesRepository repository;
    CryptoRequisitesAssembler cryptoRequisitesAssembler;

    /**
     * {@inheritDoc}
     */
    @Override
    public CryptoRequisites create(CryptoRequisitesForm form, Employee employee) {
        CryptoRequisites entity = new CryptoRequisites();
        entity.setAddressCrypto(form.getAddressCrypto());
        entity.setNetwork(form.getNetwork());
        entity.setCryptoType(form.getCryptoType());
        entity.setCurrency(form.getCurrency());
        entity.setComment(form.getComment());
        return repository.save(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<CryptoRequisites> getByUser(Employee employee) {
        return repository.findAllByCreatedBy(employee);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<CryptoRequisites> findAll(Predicate predicate, Pageable pageable, Employee employee) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QCryptoRequisites root = QCryptoRequisites.cryptoRequisites;
        builder.and(root.createdBy.id.eq(employee.getId()));
        return repository.findAll(builder.getValue(), pageable);
    }

    /**
     * Возвращает таблицу криптовалютных реквизитов для текущего пользователя.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @return ресурс таблицы с реквизитами
     */
    public TableResource<CryptoRequisitesResource> findAll(Predicate predicate, TableRequestData requestData, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QCryptoRequisites root = QCryptoRequisites.cryptoRequisites;
        builder.and(root.createdBy.id.eq(principal.getId()));
        return cryptoRequisitesAssembler.toTableResource(
                repository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<CryptoRequisites> brokersRequisites(Predicate predicate, Pageable pageable, Employee employee) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QCryptoRequisites root = QCryptoRequisites.cryptoRequisites;
        builder.and(root.createdBy.role.code.eq("ROLE_ADMIN"));
        return repository.findAll(builder.getValue(), pageable);
    }

    /**
     * Редактирует существующие криптовалютные реквизиты.
     *
     * @param entity   реквизиты для редактирования
     * @param form     форма с новыми данными
     * @param employee сотрудник, выполняющий операцию
     * @return обновлённые реквизиты
     */
    public CryptoRequisites edit(CryptoRequisites entity, CryptoRequisitesForm form, Employee employee) {
        entity.setAddressCrypto(form.getAddressCrypto());
        entity.setNetwork(form.getNetwork());
        entity.setCryptoType(form.getCryptoType());
        entity.setCurrency(form.getCurrency());
        entity.setComment(form.getComment());
        return repository.save(entity);
    }
}
