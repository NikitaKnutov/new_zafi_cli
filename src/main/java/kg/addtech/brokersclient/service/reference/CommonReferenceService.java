package kg.addtech.brokersclient.service.reference;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.form.reference.CommonReferenceForm;
import kg.addtech.brokersclient.repository.EmployeeRepository;
import kg.addtech.brokersclient.repository.reference.CommonReferenceRepository;
import kg.addtech.brokersclient.service.requisites.BankRequisitesService;
import kg.addtech.brokersclient.service.requisites.CryptoRequisitesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static kg.addtech.brokersclient.entity.reference.QCommonReference.commonReference;

/**
 * Сервис для работы с общими справочниками.
 * Обеспечивает CRUD-операции для справочных данных (валюты, статусы и т.д.).
 */
@Service
public class CommonReferenceService {

    private final CommonReferenceRepository repository;
    private final CommonReferenceTypeService commonReferenceTypeService;
    private final CryptoRequisitesService cryptoRequisitesService;
    private final BankRequisitesService bankRequisitesService;
    private final EmployeeRepository employeeRepository;

    /**
     * Создаёт экземпляр сервиса справочников.
     *
     * @param repository                репозиторий справочников
     * @param commonReferenceTypeService сервис типов справочников
     * @param cryptoRequisitesService   сервис криптовалютных реквизитов
     * @param bankRequisitesService     сервис банковских реквизитов
     * @param employeeRepository        репозиторий сотрудников
     */
    @Autowired
    public CommonReferenceService(
            JpaRepository<CommonReference, Long> repository,
            CommonReferenceTypeService commonReferenceTypeService,
            CryptoRequisitesService cryptoRequisitesService,
            BankRequisitesService bankRequisitesService,
            EmployeeRepository employeeRepository) {
        this.repository = (CommonReferenceRepository) repository;
        this.commonReferenceTypeService = commonReferenceTypeService;
        this.cryptoRequisitesService = cryptoRequisitesService;
        this.bankRequisitesService = bankRequisitesService;
        this.employeeRepository = employeeRepository;
    }

    /**
     * Возвращает страницу активных справочных записей, исключая системные.
     *
     * @param predicate условие фильтрации
     * @param pageable  параметры пагинации
     * @return страница справочных записей
     */
    @NotNull
    public Page<CommonReference> findAll(Predicate predicate, @NotNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        builder.and(commonReference.type.id.eq(1L).not());
        builder.and(commonReference.enabled.isTrue());
        return repository.findAll(builder.getValue(), pageable);
    }

    /**
     * Возвращает страницу валют, доступных для клиентов (на основе реквизитов администратора).
     *
     * @param predicate условие фильтрации
     * @param pageable  параметры пагинации
     * @return страница валют
     */
    @NotNull
    public Page<CommonReference> clientCurrency(Predicate predicate, @NotNull Pageable pageable) {
        Employee admin = employeeRepository.findByEmailOrPhone("admin", "admin");
        BooleanBuilder builder = new BooleanBuilder(predicate);
        List<CommonReference> references = bankRequisitesService.getByUser(admin)
                .stream()
                .flatMap(x -> x.getCurrency().stream())
                .collect(Collectors.toList());
        builder.and(commonReference.type.id.eq(2L));
        builder.and(commonReference.enabled.isTrue());
        builder.and(commonReference.in(references));
        return repository.findAll(builder.getValue(), pageable);
    }

    /**
     * Возвращает страницу криптовалют, доступных для клиентов.
     *
     * @param predicate условие фильтрации
     * @param pageable  параметры пагинации
     * @return страница криптовалют
     */
    @NotNull
    public Page<CommonReference> clientPurse(Predicate predicate, @NotNull Pageable pageable) {
        Employee admin = employeeRepository.findByEmailOrPhone("admin", "admin");
        BooleanBuilder builder = new BooleanBuilder(predicate);
        List<CommonReference> references = cryptoRequisitesService.getByUser(admin)
                .stream()
                .flatMap(x -> x.getCurrency().stream())
                .collect(Collectors.toList());
        builder.and(commonReference.type.id.eq(4L));
        builder.and(commonReference.enabled.isTrue());
        builder.and(commonReference.in(references));
        return repository.findAll(builder.getValue(), pageable);
    }

    /**
     * Возвращает страницу справочных записей, включая отключённые.
     *
     * @param predicate условие фильтрации
     * @param pageable  параметры пагинации
     * @return страница справочных записей
     */
    @NotNull
    public Page<CommonReference> findAllIncludeDisabled(Predicate predicate, @NotNull Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        builder.and(commonReference.type.id.eq(1L).not());
        return repository.findAll(builder.getValue(), pageable);
    }

    /**
     * Находит справочную запись по типу и коду.
     *
     * @param typeId идентификатор типа справочника
     * @param code   код записи
     * @return справочная запись или {@code null}
     */
    public CommonReference findByTypeIdAndCode(Long typeId, String code) {
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(commonReference.type.id.eq(typeId));
        builder.and(commonReference.code.eq(code));

        return repository.findOne(Objects.requireNonNull(builder.getValue()))
                .orElse(null);
    }

    /**
     * Находит все справочные записи по типу.
     *
     * @param typeId идентификатор типа справочника
     * @return список справочных записей
     */
    public List<CommonReference> findByTypeId(Long typeId) {
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(commonReference.type.id.eq(typeId));
        List<CommonReference> result = new ArrayList<>();
        for (CommonReference item : repository.findAll(Objects.requireNonNull(builder.getValue()))) {
            result.add(item);
        }
        return result;
    }

    /**
     * Находит справочную запись по типу и заголовку.
     *
     * @param typeId идентификатор типа справочника
     * @param title  заголовок записи
     * @return справочная запись или {@code null}
     */
    public CommonReference findByTypeIdAndTitle(Long typeId, String title) {
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(commonReference.type.id.eq(typeId));
        builder.and(commonReference.title.eq(title));

        return repository.findOne(Objects.requireNonNull(builder.getValue()))
                .orElse(null);
    }

    /**
     * Находит справочную запись по родителю и коду.
     *
     * @param parent родительская запись
     * @param code   код записи
     * @return справочная запись или {@code null}
     */
    public CommonReference findByParentAndCode(CommonReference parent, String code) {
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(commonReference.parent.eq(parent));
        builder.and(commonReference.code.eq(code));

        return repository.findOne(Objects.requireNonNull(builder.getValue()))
                .orElse(null);
    }

    /**
     * Находит справочную запись по идентификатору родителя и коду.
     *
     * @param parentId идентификатор родительской записи
     * @param code     код записи
     * @return справочная запись или {@code null}
     */
    public CommonReference findByParentIdAndCode(Long parentId, String code) {
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(commonReference.parent.id.eq(parentId));
        builder.and(commonReference.code.eq(code));

        return repository.findOne(Objects.requireNonNull(builder.getValue()))
                .orElse(null);
    }

    /**
     * Возвращает страницу корневых справочных записей (без родителя).
     *
     * @param predicate условие фильтрации
     * @param pageable  параметры пагинации
     * @return страница корневых записей
     */
    public Page<CommonReference> findParents(Predicate predicate, Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder(predicate);

        builder.and(commonReference.parent.isNull());

        return findAll(Objects.requireNonNull(builder.getValue()), pageable);
    }

    /**
     * Создаёт новую справочную запись.
     *
     * @param form форма с данными записи
     */
    @Transactional
    public void create(CommonReferenceForm form) {
        repository.save(
                CommonReference.builder()
                        .code(form.getCode())
                        .title(form.getTitle())
                        .enabled(true)
                        .type(form.getType())
                        .build()
        );
    }

    /**
     * Редактирует существующую справочную запись.
     *
     * @param commonReference запись для редактирования
     * @param form            форма с новыми данными
     */
    public void edit(
            CommonReference commonReference,
            CommonReferenceForm form
    ) {
        commonReference.setType(form.getType());
        commonReference.setTitle(form.getTitle());
        commonReference.setCode(form.getCode());
        commonReference.setEnabled(form.getEnabled());
        repository.save(commonReference);
    }
}
