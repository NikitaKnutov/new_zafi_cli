package kg.addtech.brokersclient.service.integration;

import kg.addtech.brokersclient.AbstractIntegrationTest;
import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.History;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.enumerated.ConversionType;
import kg.addtech.brokersclient.enumerated.HistoryStatus;
import kg.addtech.brokersclient.form.ConversionForm;
import kg.addtech.brokersclient.repository.ConversionRepository;
import kg.addtech.brokersclient.repository.HistoryRepository;
import kg.addtech.brokersclient.repository.reference.CommonReferenceRepository;
import kg.addtech.brokersclient.service.ConversionsService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConversionsServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ConversionsService conversionsService;
    @Autowired
    private ConversionRepository conversionRepository;
    @Autowired
    private HistoryRepository historyRepository;
    @Autowired
    private CommonReferenceRepository commonReferenceRepository;
    @PersistenceContext
    private EntityManager entityManager;

    private Employee testEmployee;
    private CommonReference currency1;
    private CommonReference currency2;
    private BankRequisites bankRequisites1;
    private BankRequisites bankRequisites2;

    @BeforeEach
    void setUp() {
        // Load two distinct CommonReference rows from Flyway data.
        // Flyway inserts status rows (type_id=1) and commission types (type_id=3).
        // Any two valid FK references are sufficient for the currency FK columns.
        List<CommonReference> all = commonReferenceRepository.findAll();
        assertThat(all.size()).isGreaterThanOrEqualTo(2);
        currency1 = all.get(0);
        currency2 = all.get(1);

        // Load active employee status: code="2", type_id=1
        CommonReference activeStatus = all.stream()
                .filter(r -> "2".equals(r.getCode()) && r.getType() != null && r.getType().getId().equals(1L))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Active status (code=2, type_id=1) not found in Flyway"));

        SecurityRole clientRole = entityManager.createQuery(
                        "SELECT r FROM SecurityRole r WHERE r.code = 'ROLE_CLIENT'", SecurityRole.class)
                .getSingleResult();

        testEmployee = new Employee();
        testEmployee.setEmail("conversion-test@example.com");
        testEmployee.setPassword("test");
        testEmployee.setPhone("0000000000");
        testEmployee.setFullName("Conversion Tester");
        testEmployee.setStatus(activeStatus);
        testEmployee.setRole(clientRole);
        testEmployee.setRoles(new HashSet<>());
        entityManager.persist(testEmployee);
        entityManager.flush();

        // Set up Spring Security context so @CreatedBy auditing populates conversion.createdBy.
        // This is required for the execute() test which calls conversion.getCreatedBy().
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(testEmployee, null, java.util.Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);

        // Insert bank_requisites via native SQL to bypass bean-validation @NotNull/@NotEmpty constraints.
        // All DB NOT NULL columns must be provided: current_account, bank_name, country, city,
        // street, building, office, status.
        Number bankId1 = (Number) entityManager.createNativeQuery(
                        "INSERT INTO bank_requisites " +
                                "(created_at, created_by, current_account, biq, bank_name, swift_code, country, city, street, building, office, status) " +
                                "VALUES (now(), :createdBy, 'ACC_A', 111111, 'Bank A', 'SWIFTA', 'KG', 'Bishkek', 'St A', '1', '1', true) " +
                                "RETURNING id")
                .setParameter("createdBy", testEmployee.getId())
                .getSingleResult();
        bankRequisites1 = entityManager.find(BankRequisites.class, bankId1.longValue());

        Number bankId2 = (Number) entityManager.createNativeQuery(
                        "INSERT INTO bank_requisites " +
                                "(created_at, created_by, current_account, biq, bank_name, swift_code, country, city, street, building, office, status) " +
                                "VALUES (now(), :createdBy, 'ACC_B', 222222, 'Bank B', 'SWIFTB', 'KG', 'Bishkek', 'St B', '2', '2', true) " +
                                "RETURNING id")
                .setParameter("createdBy", testEmployee.getId())
                .getSingleResult();
        bankRequisites2 = entityManager.find(BankRequisites.class, bankId2.longValue());

        entityManager.flush();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private ConversionForm buildBankForm(double amount) {
        ConversionForm form = new ConversionForm();
        form.setCurrentCurrency(currency1);
        form.setTargetCurrency(currency2);
        form.setCurrentSum(String.valueOf(amount));
        form.setExchangeRate(String.valueOf(1.2));
        form.setResultSum(String.valueOf(amount * 1.2));
        form.setCurrentBankRequisites(bankRequisites1);
        form.setTargetBankRequisites(bankRequisites2);
        form.setMarketRate(false);
        // currentIsCrypto, targetIsCrypto, reverseExchangeRate default to false in ConversionForm
        return form;
    }

    @Test
    void exchange_broker_shouldCreateExecutedConversionWithTwoHistoryRecords() {
        conversionsService.exchange(buildBankForm(1000.0), testEmployee);
        entityManager.flush();
        entityManager.clear();

        List<Conversion> conversions = conversionRepository.findAll();
        assertThat(conversions).hasSize(1);
        assertThat(conversions.get(0).getStatus().getCode()).isEqualTo("EXECUTED");

        List<History> histories = historyRepository.findByConversion(conversions.get(0));
        assertThat(histories).hasSize(2);
    }

    @Test
    void exchangeClient_shouldCreateNewConversionWithBlockedAndPendingHistory() {
        conversionsService.exchangeClient(buildBankForm(500.0), testEmployee);
        entityManager.flush();
        entityManager.clear();

        List<Conversion> conversions = conversionRepository.findAll();
        assertThat(conversions).hasSize(1);
        assertThat(conversions.get(0).getStatus().getCode()).isEqualTo("NEW");

        List<History> histories = historyRepository.findByConversion(conversions.get(0));
        assertThat(histories).hasSize(2);
        assertThat(histories).anyMatch(h -> h.getStatus() == HistoryStatus.BLOCKED);
        assertThat(histories).anyMatch(h -> h.getStatus() == HistoryStatus.PENDING);
    }

    @Test
    void findAccessibleById_shouldHideAnotherClientsConversion() {
        conversionsService.exchangeClient(buildBankForm(500.0), testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);

        assertThatThrownBy(() -> conversionsService.findAccessibleById(
                conversion.getId(),
                principal(testEmployee.getId() + 1, false)))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Conversion not found");
    }

    @Test
    void findAdminAccessibleById_shouldRejectNonAdmin() {
        conversionsService.exchangeClient(buildBankForm(500.0), testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);

        assertThatThrownBy(() -> conversionsService.findAdminAccessibleById(
                conversion.getId(),
                principal(testEmployee.getId(), false)))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Admin role required");
    }

    @Test
    void execute_shouldTransitionConversionAndHistoryToExecuted() {
        conversionsService.exchangeClient(buildBankForm(200.0), testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);
        ConversionForm execForm = buildBankForm(200.0);

        conversionsService.execute(conversion, execForm);
        entityManager.flush();
        entityManager.clear();

        Conversion executed = conversionRepository.findById(conversion.getId()).orElseThrow();
        assertThat(executed.getStatus().getCode()).isEqualTo("EXECUTED");

        List<History> histories = historyRepository.findByConversion(executed);
        assertThat(histories).allMatch(h -> h.getStatus() == HistoryStatus.EXECUTED);
    }

    @Test
    void cancel_shouldCancelConversionAndBothHistoryRecords() {
        conversionsService.exchangeClient(buildBankForm(300.0), testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);
        conversionsService.cancel(conversion);
        entityManager.flush();
        entityManager.clear();

        Conversion canceled = conversionRepository.findById(conversion.getId()).orElseThrow();
        assertThat(canceled.getStatus().getCode()).isEqualTo("CANCELED");

        List<History> histories = historyRepository.findByConversion(canceled);
        assertThat(histories).allMatch(h -> h.getStatus() == HistoryStatus.CANCELED);
    }

    @Test
    void exchange_fiatToCrypto_shouldDebitFullSourceAndCreditNetTarget() {
        ConversionForm form = buildBankForm(1000.0);
        form.setTargetIsCrypto(true);
        form.setResultSum("999999.99");
        form.setExchangeRate("2.0");

        conversionsService.exchange(form, testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);
        assertThat(conversion.getCommissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(conversion.getCommissionCurrency().getId()).isEqualTo(currency1.getId());
        assertThat(conversion.getCommissionSource()).isEqualTo(ConversionType.CURRENT);
        assertThat(conversion.getResultSum()).isEqualByComparingTo(new BigDecimal("2000.00000000"));

        List<History> histories = historyRepository.findByConversion(conversion);
        assertThat(histories).anySatisfy(h -> {
            assertThat(h.getConversionType()).isEqualTo(ConversionType.CURRENT);
            assertThat(h.getSum()).isEqualByComparingTo(new BigDecimal("-1000.0"));
        });
        assertThat(histories).anySatisfy(h -> {
            assertThat(h.getConversionType()).isEqualTo(ConversionType.TARGET);
            assertThat(h.getSum()).isEqualByComparingTo(new BigDecimal("2000.00000000"));
        });
    }

    @Test
    void exchange_fiatToFiatWithoutCommissionSource_shouldDefaultToTargetCommission() {
        ConversionForm form = buildBankForm(1000.0);
        form.setCommissionSource(null);

        conversionsService.exchange(form, testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);
        assertThat(conversion.getCommissionSource()).isEqualTo(ConversionType.TARGET);
        assertThat(conversion.getCommissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(conversion.getCommissionCurrency().getId()).isEqualTo(currency2.getId());
        assertThat(conversion.getResultSum()).isEqualByComparingTo(new BigDecimal("1200.00"));
    }

    @Test
    void exchangeClient_marketRateWithoutRate_shouldIgnoreSubmittedResultSum() {
        ConversionForm requestForm = buildBankForm(1000.0);
        requestForm.setMarketRate(true);
        requestForm.setExchangeRate(null);
        requestForm.setResultSum("999999.99");
        requestForm.setCommissionSource(null);

        conversionsService.exchangeClient(requestForm, testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);
        assertThat(conversion.getResultSum()).isNull();
        assertThat(conversion.getCommissionSum()).isNull();
        assertThat(conversion.getCommissionCurrency()).isNull();
        assertThat(conversion.getCommissionSource()).isEqualTo(ConversionType.TARGET);

        List<History> histories = historyRepository.findByConversion(conversion);
        assertThat(histories).anySatisfy(h -> {
            assertThat(h.getConversionType()).isEqualTo(ConversionType.TARGET);
            assertThat(h.getStatus()).isEqualTo(HistoryStatus.PENDING);
            assertThat(h.getSum()).isEqualByComparingTo(BigDecimal.ZERO);
        });
    }

    @Test
    void exchangeClient_marketRateWithMalformedSubmittedRate_shouldPersistUnresolved() {
        ConversionForm requestForm = buildBankForm(1000.0);
        requestForm.setMarketRate(true);
        requestForm.setExchangeRate("abc");
        requestForm.setResultSum("999999.99");
        requestForm.setCommissionSource(null);

        conversionsService.exchangeClient(requestForm, testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);
        assertThat(conversion.getExchangeRate()).isNull();
        assertThat(conversion.getResultSum()).isNull();
        assertThat(conversion.getCommissionSum()).isNull();
        assertThat(conversion.getCommissionCurrency()).isNull();
        assertThat(conversion.getCommissionSource()).isEqualTo(ConversionType.TARGET);

        List<History> histories = historyRepository.findByConversion(conversion);
        assertThat(histories).anySatisfy(h -> {
            assertThat(h.getConversionType()).isEqualTo(ConversionType.TARGET);
            assertThat(h.getStatus()).isEqualTo(HistoryStatus.PENDING);
            assertThat(h.getSum()).isEqualByComparingTo(BigDecimal.ZERO);
        });
    }

    @Test
    void exchangeClient_marketRateWithZeroSubmittedRate_shouldPersistUnresolvedAndPreserveCommissionSource() {
        ConversionForm requestForm = buildBankForm(1000.0);
        requestForm.setMarketRate(true);
        requestForm.setExchangeRate("0");
        requestForm.setResultSum("999999.99");
        requestForm.setCommissionSource("CURRENT");

        conversionsService.exchangeClient(requestForm, testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);
        assertThat(conversion.getExchangeRate()).isNull();
        assertThat(conversion.getResultSum()).isNull();
        assertThat(conversion.getCommissionSum()).isNull();
        assertThat(conversion.getCommissionCurrency()).isNull();
        assertThat(conversion.getCommissionSource()).isEqualTo(ConversionType.CURRENT);
    }

    @Test
    void execute_marketRateRequest_shouldComputeCommissionWhenRateIsResolved() {
        ConversionForm requestForm = buildBankForm(1000.0);
        requestForm.setMarketRate(true);
        requestForm.setExchangeRate(null);
        requestForm.setResultSum(null);
        requestForm.setCommissionSource("TARGET");

        conversionsService.exchangeClient(requestForm, testEmployee);
        entityManager.flush();
        entityManager.clear();

        Conversion conversion = conversionRepository.findAll().get(0);
        assertThat(conversion.getCommissionSum()).isNull();
        assertThat(conversion.getCommissionSource()).isEqualTo(ConversionType.TARGET);

        ConversionForm executeForm = buildBankForm(1000.0);
        executeForm.setExchangeRate("0.5");
        executeForm.setResultSum("1.00");
        executeForm.setCommissionSource("TARGET");

        conversionsService.execute(conversion, executeForm);
        entityManager.flush();
        entityManager.clear();

        Conversion executed = conversionRepository.findById(conversion.getId()).orElseThrow();
        assertThat(executed.getCommissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(executed.getResultSum()).isEqualByComparingTo(new BigDecimal("500.00"));

        List<History> histories = historyRepository.findByConversion(executed);
        assertThat(histories).anySatisfy(h -> {
            assertThat(h.getConversionType()).isEqualTo(ConversionType.CURRENT);
            assertThat(h.getSum()).isEqualByComparingTo(new BigDecimal("-1000.0"));
        });
        assertThat(histories).anySatisfy(h -> {
            assertThat(h.getConversionType()).isEqualTo(ConversionType.TARGET);
            assertThat(h.getSum()).isEqualByComparingTo(new BigDecimal("500.00"));
        });
    }

    @Test
    void conversion_shouldPersistCommissionFields() {
        Conversion conversion = Conversion.builder()
                .currentCurrency(currency1)
                .targetCurrency(currency2)
                .sum(new BigDecimal("1000.00"))
                .exchangeRate(new BigDecimal("1.20000000"))
                .resultSum(new BigDecimal("1200.00"))
                .commissionSum(new BigDecimal("0.00"))
                .commissionCurrency(currency1)
                .commissionSource(ConversionType.CURRENT)
                .currentBankRequisites(bankRequisites1)
                .targetBankRequisites(bankRequisites2)
                .currentIsCrypto(false)
                .targetIsCrypto(false)
                .reverseExchangeRate(false)
                .marketRate(false)
                .status(commonReferenceRepository.findAll().stream()
                        .filter(r -> "EXECUTED".equals(r.getCode())
                                && r.getType() != null
                                && r.getType().getId().equals(1L))
                        .findFirst()
                        .orElseThrow())
                .type(ActionType.CONVERSION)
                .build();

        Conversion saved = conversionRepository.saveAndFlush(conversion);
        entityManager.clear();

        Conversion reloaded = conversionRepository.findById(saved.getId()).orElseThrow();

        assertThat(reloaded.getCommissionSum()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(reloaded.getCommissionCurrency().getId()).isEqualTo(currency1.getId());
        assertThat(reloaded.getCommissionSource())
                .isEqualTo(ConversionType.CURRENT);
    }

    private EmployeePrincipalDto principal(Long id, boolean admin) {
        return EmployeePrincipalDto.builder()
                .id(id)
                .email("principal-" + id + "@example.com")
                .fullName("Principal " + id)
                .phone("000")
                .password("password")
                .enabled(true)
                .authorities(admin
                        ? List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                        : List.of())
                .sidebars(List.of())
                .build();
    }
}
