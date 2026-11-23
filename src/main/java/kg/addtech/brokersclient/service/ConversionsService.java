package kg.addtech.brokersclient.service;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.assembler.datatable.ConversionResourceAssembler;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.History;
import kg.addtech.brokersclient.entity.QConversion;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.enumerated.ConversionType;
import kg.addtech.brokersclient.form.ConversionForm;
import kg.addtech.brokersclient.repository.ConversionRepository;
import kg.addtech.brokersclient.resource.datatable.ConversionResource;
import kg.addtech.brokersclient.resource.datatable.base.TableResource;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import kg.addtech.brokersclient.table.core.TableRequestData;
import jakarta.persistence.EntityNotFoundException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Сервис для управления конверсиями валют.
 * Обеспечивает обмен валют, создание заявок на конверсию и управление их статусами.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class ConversionsService {

    ConversionRepository conversionRepository;
    HistoryService historyService;
    CommonReferenceService commonReferenceService;
    ConversionResourceAssembler conversionResourceAssembler;
    ConversionCommissionCalculator commissionCalculator;

    @Transactional(readOnly = true)
    public Conversion findAccessibleById(Long id, EmployeePrincipalDto principal) {
        Conversion conversion = findByIdOrThrow(id);
        if (hasAdminRole(principal)) {
            return conversion;
        }
        if (conversion.getCreatedBy() != null
                && principal != null
                && Objects.equals(conversion.getCreatedBy().getId(), principal.getId())) {
            return conversion;
        }
        throw conversionNotFound();
    }

    @Transactional(readOnly = true)
    public Conversion findAdminAccessibleById(Long id, EmployeePrincipalDto principal) {
        if (!hasAdminRole(principal)) {
            throw new AccessDeniedException("Admin role required");
        }
        return findByIdOrThrow(id);
    }

    /**
     * Выполняет мгновенный обмен валют.
     * Создаёт конверсию со статусом EXECUTED и записывает историю операции.
     *
     * @param conversionForm форма с данными конверсии
     * @param employee       сотрудник, выполняющий операцию
     */
    @Transactional
    public void exchange(ConversionForm conversionForm, Employee employee) {
        Conversion conversion = Conversion.builder()
                .currentCurrency(conversionForm.getCurrentCurrency())
                .targetCurrency(conversionForm.getTargetCurrency())
                .sum(conversionForm.getCurrentSumAmount())
                .exchangeRate(conversionForm.getExchangeRateAmount())
                .resultSum(conversionForm.getResultSumAmount())
                .currentBankRequisites(conversionForm.getCurrentBankRequisites())
                .currentCryptoRequisites(conversionForm.getCurrentCryptoRequisites())
                .targetBankRequisites(conversionForm.getTargetBankRequisites())
                .targetCryptoRequisites(conversionForm.getTargetCryptoRequisites())
                .currentIsCrypto(conversionForm.getCurrentIsCrypto())
                .targetIsCrypto(conversionForm.getTargetIsCrypto())
                .reverseExchangeRate(conversionForm.getReverseExchangeRate())
                .marketRate(false)
                .status(commonReferenceService.findByTypeIdAndCode(1L, "EXECUTED"))
                .type(ActionType.CONVERSION)
                .build();
        applyCommission(conversion, conversionForm, false);
        conversion = conversionRepository.save(conversion);
        historyService.exchange(conversion, employee);
    }

    /**
     * Создаёт заявку на обмен валют от клиента.
     * Создаёт конверсию со статусом NEW для последующего исполнения администратором.
     *
     * @param conversionForm форма с данными конверсии
     * @param employee       клиент, создающий заявку
     */
    @Transactional
    public void exchangeClient(ConversionForm conversionForm, Employee employee) {
        boolean marketRate = Boolean.TRUE.equals(conversionForm.getMarketRate());
        Conversion conversion = Conversion.builder()
                .currentCurrency(conversionForm.getCurrentCurrency())
                .targetCurrency(conversionForm.getTargetCurrency())
                .sum(conversionForm.getCurrentSumAmount())
                .exchangeRate(marketRate ? null : conversionForm.getExchangeRateAmount())
                .resultSum(marketRate ? null : conversionForm.getResultSumAmount())
                .status(commonReferenceService.findByTypeIdAndCode(1L, "NEW"))
                .type(ActionType.CONVERSION)
                .currentIsCrypto(conversionForm.getCurrentIsCrypto())
                .targetIsCrypto(conversionForm.getTargetIsCrypto())
                .reverseExchangeRate(conversionForm.getReverseExchangeRate())
                .marketRate(marketRate)
                .build();
        applyCommission(conversion, conversionForm, marketRate);
        conversionRepository.save(conversion);
        // Передаём реального пользователя, который создал поручение (employee),
        // чтобы история и дальнейшие операции были правильно привязаны.
        historyService.exchangeClient(conversion, employee);
    }

    /**
     * Отменяет конверсию.
     * Отменяет все связанные записи истории и устанавливает статус CANCELED.
     *
     * @param conversion конверсия для отмены
     */
    public void cancel(Conversion conversion) {
        List<History> histories = historyService.findByConversion(conversion);
        histories.forEach(historyService::cancel);
        conversion.setStatus(commonReferenceService.findByTypeIdAndCode(1L, "CANCELED"));
        conversionRepository.save(conversion);
    }

    /**
     * Исполняет заявку на конверсию.
     * Обновляет данные конверсии из формы и устанавливает статус EXECUTED.
     *
     * @param conversion конверсия для исполнения
     * @param form       форма с актуальными данными
     */
    @Transactional
    public void execute(Conversion conversion, ConversionForm form) {
        conversion.setCurrentCurrency(form.getCurrentCurrency());
        conversion.setTargetCurrency(form.getTargetCurrency());
        conversion.setSum(form.getCurrentSumAmount());
        conversion.setExchangeRate(form.getExchangeRateAmount());
        conversion.setResultSum(form.getResultSumAmount());
        conversion.setCurrentBankRequisites(form.getCurrentBankRequisites());
        conversion.setCurrentCryptoRequisites(form.getCurrentCryptoRequisites());
        conversion.setTargetBankRequisites(form.getTargetBankRequisites());
        conversion.setTargetCryptoRequisites(form.getTargetCryptoRequisites());
        conversion.setCurrentIsCrypto(form.getCurrentIsCrypto());
        conversion.setTargetIsCrypto(form.getTargetIsCrypto());
        conversion.setStatus(commonReferenceService.findByTypeIdAndCode(1L, "EXECUTED"));
        conversion.setMarketRate(form.getMarketRate());
        conversion.setReverseExchangeRate(form.getReverseExchangeRate());
        applyCommission(conversion, form, false);
        conversion = conversionRepository.save(conversion);
        historyService.exchangeClientExecute(conversion, conversion.getCreatedBy());
    }

    /**
     * Возвращает таблицу конверсий по указанному статусу.
     * Для не-администраторов возвращает только собственные конверсии.
     *
     * @param predicate   условие фильтрации
     * @param requestData параметры запроса таблицы
     * @param principal   текущий пользователь
     * @param status      статус конверсий для фильтрации
     * @return ресурс таблицы с конверсиями
     */
    public TableResource<ConversionResource> findAll(
            Predicate predicate,
            TableRequestData requestData,
            EmployeePrincipalDto principal,
            String status
    ) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QConversion root = QConversion.conversion;
        builder.and(root.status.code.eq(status.toUpperCase(Locale.ROOT)));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(root.createdBy.id.eq(principal.getId()));
        }
        return conversionResourceAssembler.toTableResource(
                conversionRepository.findAll(builder.getValue(), requestData.getPageable()),
                requestData
        );
    }

    /**
     * Возвращает количество конверсий по указанному статусу.
     * Для не-администраторов считает только собственные конверсии.
     *
     * @param predicate условие фильтрации
     * @param principal текущий пользователь
     * @param status    статус конверсий для фильтрации
     * @return количество конверсий
     */
    public Long count(Predicate predicate, EmployeePrincipalDto principal, String status) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QConversion root = QConversion.conversion;
        builder.and(root.status.code.eq(status.toUpperCase(Locale.ROOT)));
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(root.createdBy.id.eq(principal.getId()));
        }
        return conversionRepository.count(builder.getValue());
    }

    /**
     * Возвращает общее количество конверсий.
     * Для не-администраторов считает только собственные конверсии.
     *
     * @param predicate условие фильтрации
     * @param principal текущий пользователь
     * @return количество конверсий
     */
    public Long count(Predicate predicate, EmployeePrincipalDto principal) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        QConversion root = QConversion.conversion;
        if (!principal.hasRole("ROLE_ADMIN")) {
            builder.and(root.createdBy.id.eq(principal.getId()));
        }
        return conversionRepository.count(builder.getValue());
    }

    private void applyCommission(Conversion conversion, ConversionForm form, boolean deferIfRateMissing) {
        ConversionType requestedSource = parseCommissionSource(form.getCommissionSource());
        ConversionType effectiveSource = resolveCommissionSource(conversion, form, requestedSource);
        ConversionType normalizedSource = commissionCalculator.normalizeCommissionSource(
                form.getCurrentIsCrypto(),
                form.getTargetIsCrypto(),
                effectiveSource);

        if (deferIfRateMissing && conversion.getExchangeRate() == null) {
            conversion.setCommissionSource(normalizedSource);
            conversion.setCommissionSum(null);
            conversion.setCommissionCurrency(null);
            conversion.setResultSum(null);
            return;
        }

        ConversionCommissionCalculation calculation = commissionCalculator.calculate(
                form.getCurrentCurrency(),
                form.getTargetCurrency(),
                form.getCurrentSumAmount(),
                form.getExchangeRateAmount(),
                form.getCurrentIsCrypto(),
                form.getTargetIsCrypto(),
                form.getReverseExchangeRate(),
                effectiveSource);

        conversion.setResultSum(calculation.resultSum());
        conversion.setCommissionSum(calculation.commissionSum());
        conversion.setCommissionCurrency(calculation.commissionCurrency());
        conversion.setCommissionSource(calculation.commissionSource());
    }

    private ConversionType parseCommissionSource(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ConversionType.valueOf(value);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private ConversionType resolveCommissionSource(
            Conversion conversion,
            ConversionForm form,
            ConversionType requestedSource) {

        if (requestedSource != null) {
            return requestedSource;
        }
        if (conversion.getCommissionSource() != null) {
            return conversion.getCommissionSource();
        }
        if (!form.getCurrentIsCrypto() && !form.getTargetIsCrypto()) {
            return ConversionType.TARGET;
        }
        return null;
    }

    private Conversion findByIdOrThrow(Long id) {
        if (id == null) {
            throw conversionNotFound();
        }
        return conversionRepository.findById(id)
                .orElseThrow(this::conversionNotFound);
    }

    private EntityNotFoundException conversionNotFound() {
        return new EntityNotFoundException("Conversion not found");
    }

    private boolean hasAdminRole(EmployeePrincipalDto principal) {
        return principal != null && principal.hasRole("ROLE_ADMIN");
    }
}
