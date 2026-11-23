package kg.addtech.brokersclient.service;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.History;
import kg.addtech.brokersclient.entity.QHistory;
import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.enumerated.ConversionType;
import kg.addtech.brokersclient.enumerated.HistoryStatus;
import kg.addtech.brokersclient.form.BankAccountForm;
import kg.addtech.brokersclient.form.CollectionForm;
import kg.addtech.brokersclient.form.DistillationForm;
import kg.addtech.brokersclient.form.ExpulsionFilter;
import kg.addtech.brokersclient.form.requisites.DetailsAccountForm;
import kg.addtech.brokersclient.form.requisites.HistoryForm;
import kg.addtech.brokersclient.repository.HistoryRepository;
import kg.addtech.brokersclient.service.requisites.BankRequisitesService;
import kg.addtech.brokersclient.service.requisites.CryptoRequisitesService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Сервис для работы с историей операций.
 * Обеспечивает запись и управление историей финансовых операций клиентов.
 */
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HistoryService {

    HistoryRepository historyRepository;
    BankRequisitesService bankRequisitesService;
    CryptoRequisitesService cryptoRequisitesService;
    EntityManager entityManager;

    /**
     * Создаёт экземпляр сервиса истории.
     *
     * @param historyRepository       репозиторий истории
     * @param bankRequisitesService   сервис банковских реквизитов
     * @param cryptoRequisitesService сервис криптовалютных реквизитов
     */
    public HistoryService(
            HistoryRepository historyRepository,
            BankRequisitesService bankRequisitesService,
            CryptoRequisitesService cryptoRequisitesService,
            EntityManager entityManager) {

        this.historyRepository = historyRepository;
        this.bankRequisitesService = bankRequisitesService;
        this.cryptoRequisitesService = cryptoRequisitesService;
        this.entityManager = entityManager;
    }

    /**
     * Создаёт запись истории для операции ввода средств.
     *
     * @param entity   сущность ввода
     * @param employee сотрудник, выполняющий операцию
     * @return созданная запись истории
     */
    public History input(Input entity, Employee employee) {
        History history = History.builder()
                .currency(entity.getCurrency())
                .sum(entity.getSum())
                .type(ActionType.INPUT)
                .client(employee)
                .brokerBankRequisites(entity.getBrokerBankRequisites())
                .status(HistoryStatus.PENDING)
                .build();
        return historyRepository.save(history);
    }

    /**
     * Сохраняет запись истории.
     *
     * @param history запись истории для сохранения
     * @return сохранённая запись истории
     */
    public History save(History history) {
        return historyRepository.save(history);
    }

    /**
     * Создаёт запись истории для операции вывода средств.
     *
     * @param entity   сущность вывода
     * @param employee сотрудник, выполняющий операцию
     * @return созданная запись истории
     */
    public History output(Output entity, Employee employee) {
        History history = History.builder()
                .currency(entity.getCurrency())
                .sum(entity.getSum().negate())
                .type(ActionType.OUTPUT)
                .status(HistoryStatus.BLOCKED)
                .brokerBankRequisites(entity.getBrokerBankRequisites())
                .bankRequisites(entity.getBankRequisites())
                .client(employee)
                .build();
        return historyRepository.save(history);
    }


    /**
     * Создаёт запись истории для криптовалютного ввода.
     *
     * @param entity   сущность ввода
     * @param employee сотрудник, выполняющий операцию
     * @return созданная запись истории
     */
    public History cryptoInput(Input entity, Employee employee) {
        History history = History.builder()
                .currency(entity.getCurrency())
                .sum(entity.getSum())
                .status(HistoryStatus.PENDING)
                .type(ActionType.CRYPTO_INPUT)
                .brokerPurseRequisites(entity.getBrokerPurseRequisites())
                .client(employee)
                .build();
        return historyRepository.save(history);
    }

    /**
     * Создаёт запись истории для криптовалютного вывода.
     *
     * @param entity   сущность вывода
     * @param employee сотрудник, выполняющий операцию
     * @return созданная запись истории
     */
    public History cryptoOutput(Output entity, Employee employee) {
        History history = History.builder()
                .currency(entity.getCurrency())
                .sum(entity.getSum().negate())
                .status(HistoryStatus.BLOCKED)
                .type(ActionType.CRYPTO_OUTPUT)
                .brokerPurseRequisites(entity.getBrokerPurseRequisites())
                .purseRequisites(entity.getPurseRequisites())
                .client(employee)
                .build();
        return historyRepository.save(history);
    }

    /**
     * Исполняет операцию из истории.
     * Устанавливает статус EXECUTED.
     *
     * @param history запись истории для исполнения
     */
    public void execute(History history) {
        history.setStatus(HistoryStatus.EXECUTED);
        historyRepository.save(history);
    }

    /**
     * Отменяет операцию из истории.
     * Устанавливает статус CANCELED.
     *
     * @param history запись истории для отмены
     * @return обновлённая запись истории
     */
    public History cancel(History history) {
        history.setStatus(HistoryStatus.CANCELED);
        return historyRepository.save(history);
    }

    /**
     * Возвращает банковские счета клиента.
     *
     * @param employee сотрудник (клиент)
     * @return коллекция форм банковских счетов
     */
    @Transactional
    public CollectionForm<BankAccountForm> getClientBankAccount(Employee employee) {
        List<BankAccountForm> clientBankAccount = historyRepository.getClientBankAccount(employee.getId());
        return new CollectionForm<>(clientBankAccount);
    }

    /**
     * Возвращает криптовалютные кошельки клиента.
     *
     * @param employee сотрудник (клиент)
     * @return коллекция форм криптовалютных кошельков
     */
    @Transactional
    public CollectionForm<BankAccountForm> getClientPurseAccount(Employee employee) {
        List<BankAccountForm> clientPurseAccount = historyRepository.getClientPurseAccount(employee.getId());
        return new CollectionForm<>(clientPurseAccount);
    }

    /**
     * Возвращает банковские счета брокера для конверсии.
     *
     * @param employee   сотрудник
     * @param requisites банковские реквизиты
     * @return коллекция форм банковских счетов
     */
    public CollectionForm<BankAccountForm> getBrokerBankAccountConversation(Employee employee, BankRequisites requisites) {

        return new CollectionForm<>(historyRepository.getBrokerBankAccount(List.of(requisites)));
    }

    /**
     * Возвращает криптовалютные кошельки брокера для конверсии.
     *
     * @param employee   сотрудник
     * @param requisites криптовалютные реквизиты
     * @return коллекция форм криптовалютных кошельков
     */
    public CollectionForm<BankAccountForm> getBrokerPurseAccountConversation(Employee employee, CryptoRequisites requisites) {
        return new CollectionForm<>(historyRepository.getBrokerPurseAccount(List.of(requisites)));
    }

    /**
     * Возвращает банковские счета брокера для указанного сотрудника.
     *
     * @param employee сотрудник
     * @return коллекция форм банковских счетов
     */
    public CollectionForm<BankAccountForm> getBrokerBankAccount(Employee employee) {
        List<BankRequisites> requisites = bankRequisitesService.getByUser(employee);

        return new CollectionForm<>(requisites.isEmpty() ? null : historyRepository.getBrokerBankAccount(requisites));
    }

    /**
     * Возвращает криптовалютные кошельки брокера для указанного сотрудника.
     *
     * @param employee сотрудник
     * @return коллекция форм криптовалютных кошельков
     */
    public CollectionForm<BankAccountForm> getBrokerPurseAccount(Employee employee) {
        List<CryptoRequisites> requisites = cryptoRequisitesService.getByUser(employee);
        return new CollectionForm<>(requisites.isEmpty() ? null : historyRepository.getBrokerPurseAccount(requisites));
    }

    /**
     * Находит историю по идентификаторам валюты и банка.
     *
     * @param bankId     идентификатор банковских реквизитов
     * @param currencyId идентификатор валюты
     * @return список форм истории
     */
    public List<HistoryForm> findByCurrencyIdAndBankId(Long bankId, Long currencyId) {
        List<History> histories = historyRepository.findByCurrencyIdAndBrokerBankRequisitesIdAndStatusOrderByIdDesc(currencyId, bankId, HistoryStatus.EXECUTED);
        return histories.stream().map(HistoryForm::new).collect(Collectors.toList());
    }

    /**
     * Находит записи истории по конверсии.
     *
     * @param conversion конверсия
     * @return список записей истории
     */
    public List<History> findByConversion(Conversion conversion) {
        return historyRepository.findByConversion(conversion);
    }

    /**
     * Находит историю по идентификаторам валюты и криптокошелька.
     *
     * @param purseRequisitesId идентификатор криптовалютных реквизитов
     * @param currencyId        идентификатор валюты
     * @return список форм истории
     */
    public List<HistoryForm> findByCurrencyIdAndPurseId(Long purseRequisitesId, Long currencyId) {
        List<History> histories = historyRepository.findByCurrencyIdAndBrokerPurseRequisitesIdAndStatusOrderByIdDesc(currencyId, purseRequisitesId, HistoryStatus.EXECUTED);
        return histories.stream().map(HistoryForm::new).collect(Collectors.toList());
    }

    /**
     * Записывает историю для мгновенного обмена валют.
     * Создаёт две записи: для исходной и целевой валюты.
     *
     * @param conversion конверсия
     * @param employee   сотрудник, выполняющий операцию
     */
    public void exchange(Conversion conversion, Employee employee) {

        History history = History.builder()
                .currency(conversion.getCurrentCurrency())
                .sum(conversion.getSum().negate())
                .type(conversion.getType())
                .client(employee)
                .conversionType(ConversionType.CURRENT)
                .status(HistoryStatus.EXECUTED)
                .build();

        History targetHistory = History.builder()
                .currency(conversion.getTargetCurrency())
                .sum(conversion.getResultSum())
                .type(conversion.getType())
                .client(employee)
                .conversionType(ConversionType.TARGET)
                .status(HistoryStatus.EXECUTED)
                .build();

        history.setConversion(conversion);
        targetHistory.setConversion(conversion);
        if (conversion.getCurrentIsCrypto()) {
            history.setBrokerPurseRequisites(conversion.getCurrentCryptoRequisites());
            history.setType(ActionType.CRYPTO_CONVERSION);
        } else {
            history.setBrokerBankRequisites(conversion.getCurrentBankRequisites());
            history.setType(ActionType.CONVERSION);
        }
        if (conversion.getTargetIsCrypto()) {
            targetHistory.setBrokerPurseRequisites(conversion.getTargetCryptoRequisites());
            targetHistory.setType(ActionType.CRYPTO_CONVERSION);
        } else {
            targetHistory.setBrokerBankRequisites(conversion.getTargetBankRequisites());
            targetHistory.setType(ActionType.CONVERSION);
        }
        historyRepository.save(history);
        historyRepository.save(targetHistory);
    }

    /**
     * Исполняет заявку на обмен от клиента.
     * Обновляет существующие записи истории и устанавливает статус EXECUTED.
     *
     * @param conversion конверсия
     * @param employee   сотрудник, выполняющий операцию
     */
    public void exchangeClientExecute(Conversion conversion, Employee employee) {

        History history = historyRepository.findByConversionAndAndConversionType(conversion, ConversionType.CURRENT)
                .setCurrency(conversion.getCurrentCurrency())
                .setSum(conversion.getSum().negate())
                .setType(conversion.getType())
                .setClient(employee)
                .setConversionType(ConversionType.CURRENT)
                .setStatus(HistoryStatus.EXECUTED);

        History targetHistory = historyRepository.findByConversionAndAndConversionType(conversion, ConversionType.TARGET)
                .setCurrency(conversion.getTargetCurrency())
                .setSum(conversion.getResultSum())
                .setType(conversion.getType())
                .setClient(employee)
                .setConversionType(ConversionType.TARGET)
                .setStatus(HistoryStatus.EXECUTED);

        history.setConversion(conversion);
        targetHistory.setConversion(conversion);
        if (conversion.getCurrentIsCrypto()) {
            history.setBrokerPurseRequisites(conversion.getCurrentCryptoRequisites());
            history.setType(ActionType.CRYPTO_CONVERSION);
        } else {
            history.setBrokerBankRequisites(conversion.getCurrentBankRequisites());
            history.setType(ActionType.CONVERSION);
        }
        if (conversion.getTargetIsCrypto()) {
            targetHistory.setBrokerPurseRequisites(conversion.getTargetCryptoRequisites());
            targetHistory.setType(ActionType.CRYPTO_CONVERSION);
        } else {
            targetHistory.setBrokerBankRequisites(conversion.getTargetBankRequisites());
            targetHistory.setType(ActionType.CONVERSION);
        }
        historyRepository.save(history);
        historyRepository.save(targetHistory);
    }

    /**
     * Записывает историю для заявки на обмен от клиента.
     * Создаёт записи со статусами BLOCKED и PENDING для последующего исполнения.
     *
     * @param conversion конверсия
     * @param employee   клиент, создающий заявку
     */
    public void exchangeClient(Conversion conversion, Employee employee) {

        History history = History.builder()
                .currency(conversion.getCurrentCurrency())
                .sum(conversion.getSum().negate())
                .type(conversion.getType())
                .client(employee)
                .conversionType(ConversionType.CURRENT)
                .status(HistoryStatus.BLOCKED)
                .build();

        History targetHistory = History.builder()
                .currency(conversion.getTargetCurrency())
                .sum(Objects.isNull(conversion.getResultSum()) ? BigDecimal.ZERO : conversion.getResultSum())
                .type(conversion.getType())
                .client(employee)
                .conversionType(ConversionType.TARGET)
                .status(HistoryStatus.PENDING)
                .build();

        if (conversion.getCurrentIsCrypto()) {
            history.setBrokerPurseRequisites(conversion.getCurrentCryptoRequisites());
            history.setType(ActionType.CRYPTO_CONVERSION);
        } else {
            history.setBrokerBankRequisites(conversion.getCurrentBankRequisites());
            history.setType(ActionType.CONVERSION);
        }
        if (conversion.getTargetIsCrypto()) {
            targetHistory.setBrokerPurseRequisites(conversion.getTargetCryptoRequisites());
            targetHistory.setType(ActionType.CRYPTO_CONVERSION);
        } else {
            targetHistory.setBrokerBankRequisites(conversion.getTargetBankRequisites());
            targetHistory.setType(ActionType.CONVERSION);
        }

        history.setConversion(conversion);
        targetHistory.setConversion(conversion);
        historyRepository.save(history);
        historyRepository.save(targetHistory);
    }

    /**
     * Возвращает детали банковского счёта по валюте и реквизитам.
     *
     * @param currency       валюта
     * @param bankRequisites банковские реквизиты
     * @return список форм с деталями счёта
     */
    public List<DetailsAccountForm> getBankDetails(CommonReference currency, BankRequisites bankRequisites) {
        return historyRepository.getBankDetails(currency, bankRequisites);
    }

    /**
     * Возвращает детали криптовалютного кошелька по валюте и реквизитам.
     *
     * @param currency         валюта
     * @param cryptoRequisites криптовалютные реквизиты
     * @return объект с деталями кошелька
     */
    public Object getCryptoDetails(CommonReference currency, CryptoRequisites cryptoRequisites) {
        return historyRepository.getCryptoDetails(currency, cryptoRequisites);
    }

    /**
     * Выполняет банковскую перегонку средств между клиентами.
     * Создаёт две записи истории: списание у отправителя и зачисление получателю.
     *
     * @param form форма с данными перегонки
     */
    @Transactional
    public void distillationBank(DistillationForm form) {
        History history = History.builder()
                .currency(form.getCurrentCurrency())
                .sum(form.getCurrentSumAmount().negate())
                .type(ActionType.DISTILLATION_BANK)
                .client(form.getCurrentClient())
                .brokerBankRequisites(form.getCurrentRequisites())
                .status(HistoryStatus.EXECUTED)
                .build();

        History targetHistory = History.builder()
                .currency(form.getTargetCurrency())
                .sum(form.getTargetSumAmount())
                .type(ActionType.DISTILLATION_BANK)
                .client(form.getTargetClient())
                .brokerBankRequisites(form.getTargetRequisites())
                .status(HistoryStatus.EXECUTED)
                .build();

        historyRepository.save(history);
        historyRepository.save(targetHistory);
    }


    /**
     * Выполняет криптовалютную перегонку средств между клиентами.
     * Создаёт две записи истории: списание у отправителя и зачисление получателю.
     *
     * @param form форма с данными перегонки
     */
    @Transactional
    public void distillationCrypto(DistillationForm form) {
        History history = History.builder()
                .currency(form.getCurrentCurrency())
                .sum(form.getCurrentSumAmount().negate())
                .type(ActionType.DISTILLATION_CRYPTO)
                .client(form.getCurrentClient())
                .brokerPurseRequisites(form.getCurrentCryptoRequisites())
                .status(HistoryStatus.EXECUTED)
                .build();

        History targetHistory = History.builder()
                .currency(form.getTargetCurrency())
                .sum(form.getTargetSumAmount())
                .type(ActionType.DISTILLATION_CRYPTO)
                .client(form.getTargetClient())
                .brokerPurseRequisites(form.getTargetCryptoRequisites())
                .status(HistoryStatus.EXECUTED)
                .build();

        historyRepository.save(history);
        historyRepository.save(targetHistory);
    }

    /**
     * Возвращает историю операций для сотрудника.
     * Для не-администраторов возвращает только собственные операции.
     *
     * @param employee сотрудник
     * @return список форм истории
     */
    public List<HistoryForm> get(Employee employee) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();

        QHistory root = QHistory.history;
        booleanBuilder.and(root.status.eq(HistoryStatus.EXECUTED));

        if (!employee.hasRole("ROLE_ADMIN"))
            booleanBuilder.and(root.client.eq(employee));

        return findHistoryForms(booleanBuilder);
    }

    /**
     * Возвращает отфильтрованную историю операций.
     * Применяет фильтры по дате и сотруднику.
     *
     * @param employee сотрудник
     * @param filter   фильтр для выборки
     * @return список форм истории
     */
    public List<HistoryForm> get(Employee employee, ExpulsionFilter filter) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QHistory root = QHistory.history;
        booleanBuilder.and(root.status.eq(HistoryStatus.EXECUTED));

        if (!employee.hasRole("ROLE_ADMIN"))
            booleanBuilder.and(root.client.eq(employee));
        else {
            if (Objects.nonNull(filter.getEmployee()))
                booleanBuilder.and(root.client.eq(filter.getEmployee()));
        }

        if (Objects.nonNull(filter.getDateFrom()))
            booleanBuilder.and(root.createdAt.after(filter.getDateFrom().atStartOfDay()));

        if (Objects.nonNull(filter.getDateTo()))
            booleanBuilder.and(root.createdAt.before(filter.getDateTo().atStartOfDay()));

        return findHistoryForms(booleanBuilder);
    }

    private List<HistoryForm> findHistoryForms(BooleanBuilder booleanBuilder) {
        QHistory root = QHistory.history;

        return new JPAQuery<History>(entityManager)
                .select(root)
                .from(root)
                .leftJoin(root.client).fetchJoin()
                .leftJoin(root.currency).fetchJoin()
                .leftJoin(root.conversion).fetchJoin()
                .leftJoin(root.conversion.commissionCurrency).fetchJoin()
                .leftJoin(root.input).fetchJoin()
                .leftJoin(root.output).fetchJoin()
                .leftJoin(root.purseRequisites).fetchJoin()
                .where(booleanBuilder.getValue())
                .orderBy(root.id.desc())
                .fetch()
                .stream()
                .map(HistoryForm::new)
                .collect(Collectors.toList());
    }
}
