package kg.addtech.brokersclient.service.integration;

import kg.addtech.brokersclient.AbstractIntegrationTest;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.History;
import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.enumerated.HistoryStatus;
import kg.addtech.brokersclient.form.BankAccountForm;
import kg.addtech.brokersclient.form.CollectionForm;
import kg.addtech.brokersclient.repository.HistoryRepository;
import kg.addtech.brokersclient.repository.reference.CommonReferenceRepository;
import kg.addtech.brokersclient.repository.requisites.BankRequisitesRepository;
import kg.addtech.brokersclient.repository.requisites.CryptoRequisitesRepository;
import kg.addtech.brokersclient.service.HistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;

class HistoryServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private HistoryService historyService;
    @Autowired
    private HistoryRepository historyRepository;
    @Autowired
    private CommonReferenceRepository commonReferenceRepository;
    @Autowired
    private BankRequisitesRepository bankRequisitesRepository;
    @Autowired
    private CryptoRequisitesRepository cryptoRequisitesRepository;
    @PersistenceContext
    private EntityManager entityManager;

    private Employee testEmployee;
    private CommonReference currency;
    private BankRequisites bankRequisites;
    private CryptoRequisites cryptoRequisites;

    @BeforeEach
    void setUp() {
        // Use any available CommonReference as the "currency" FK for History.
        // The Flyway migration inserts status rows (type_id=1) and commission types (type_id=3)
        // but no currency (type_id=2) rows. Any valid FK reference satisfies the DB constraint.
        currency = commonReferenceRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No ref_common_reference rows found from Flyway"));

        // Load active employee status: code="2", type_id=1
        CommonReference activeStatus = commonReferenceRepository.findAll().stream()
                .filter(r -> "2".equals(r.getCode()) && r.getType() != null && r.getType().getId().equals(1L))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Active status (code=2, type_id=1) not in Flyway"));

        SecurityRole clientRole = entityManager.createQuery(
                        "SELECT r FROM SecurityRole r WHERE r.code = 'ROLE_CLIENT'", SecurityRole.class)
                .getSingleResult();

        testEmployee = new Employee();
        testEmployee.setEmail("history-test@example.com");
        testEmployee.setPassword("test");
        testEmployee.setFullName("Test Employee");
        testEmployee.setPhone("0000000000");
        testEmployee.setStatus(activeStatus);
        testEmployee.setRole(clientRole);
        testEmployee.setRoles(new HashSet<>());
        entityManager.persist(testEmployee);

        // Use native SQL to bypass bean validation for BankRequisites
        // (many @NotNull/@NotEmpty fields are required but irrelevant for History tests)
        // created_by must reference an existing employee — use the Flyway-inserted admin.
        // RETURNING id avoids the fragile ORDER BY id DESC LIMIT 1 pattern.
        Number bankId = (Number) entityManager.createNativeQuery(
                        "INSERT INTO bank_requisites " +
                                "(created_at, created_by, current_account, biq, bank_name, swift_code, country, city, street, building, office, status) " +
                                "VALUES (now(), :createdBy, 'TEST_ACC_001', 123456, 'Test Bank', 'TESTSWIFT', 'KG', 'Bishkek', 'Test St', '1', '1', true) " +
                                "RETURNING id")
                .setParameter("createdBy", testEmployee.getId())
                .getSingleResult();
        bankRequisites = entityManager.find(BankRequisites.class, bankId.longValue());

        // Insert crypto_requisites via native SQL — needs network and crypto_type FK references.
        // Flyway inserts no rows for type_id=4 or type_id=5, so we reuse the currency row
        // (a valid ref_common_reference FK) for both network and crypto_type columns.
        // RETURNING id avoids the fragile ORDER BY id DESC LIMIT 1 pattern.
        Number cryptoId = (Number) entityManager.createNativeQuery(
                        "INSERT INTO crypto_requisites " +
                                "(created_at, created_by, address_crypto, network, crypto_type) " +
                                "VALUES (now(), :createdBy, '0xTESTWALLET', :network, :cryptoType) " +
                                "RETURNING id")
                .setParameter("createdBy", testEmployee.getId())
                .setParameter("network", currency.getId())
                .setParameter("cryptoType", currency.getId())
                .getSingleResult();
        cryptoRequisites = entityManager.find(CryptoRequisites.class, cryptoId.longValue());

        entityManager.flush();
    }

    @Test
    void input_shouldCreateHistoryWithPendingStatus() {
        Input input = new Input();
        input.setCurrency(currency);
        input.setSum(BigDecimal.valueOf(1000.0));
        input.setType(ActionType.INPUT);
        input.setBrokerBankRequisites(bankRequisites);

        History history = historyService.input(input, testEmployee);

        assertThat(history.getId()).isNotNull();
        assertThat(history.getStatus()).isEqualTo(HistoryStatus.PENDING);
        assertThat(history.getType()).isEqualTo(ActionType.INPUT);
        assertThat(history.getSum()).isEqualByComparingTo(BigDecimal.valueOf(1000.0));
    }

    @Test
    void output_shouldCreateHistoryWithBlockedStatusAndNegativeSum() {
        Output output = new Output();
        output.setCurrency(currency);
        output.setSum(BigDecimal.valueOf(500.0));
        output.setType(ActionType.OUTPUT);
        output.setBankRequisites(bankRequisites);
        output.setBrokerBankRequisites(bankRequisites);

        History history = historyService.output(output, testEmployee);

        assertThat(history.getStatus()).isEqualTo(HistoryStatus.BLOCKED);
        assertThat(history.getSum()).isEqualByComparingTo(BigDecimal.valueOf(-500.0));
    }

    @Test
    void execute_shouldChangeStatusToExecuted() {
        History history = History.builder()
                .currency(currency).sum(BigDecimal.valueOf(100.0)).type(ActionType.INPUT)
                .status(HistoryStatus.PENDING).client(testEmployee)
                .build();
        historyRepository.save(history);

        historyService.execute(history);

        entityManager.flush();
        entityManager.clear();

        History updated = historyRepository.findById(history.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(HistoryStatus.EXECUTED);
    }

    @Test
    void cancel_shouldChangeStatusToCanceled() {
        History history = History.builder()
                .currency(currency).sum(BigDecimal.valueOf(100.0)).type(ActionType.OUTPUT)
                .status(HistoryStatus.BLOCKED).client(testEmployee)
                .build();
        historyRepository.save(history);

        historyService.cancel(history);

        entityManager.flush();
        entityManager.clear();

        History updated = historyRepository.findById(history.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(HistoryStatus.CANCELED);
    }

    @Test
    void getClientBankAccount_shouldAggregateOnlyExecutedRecords() {
        // EXECUTED — should be included in balance
        History executed = History.builder()
                .currency(currency).sum(BigDecimal.valueOf(1000.0)).type(ActionType.INPUT)
                .status(HistoryStatus.EXECUTED).client(testEmployee)
                .bankRequisites(bankRequisites).build();
        historyRepository.save(executed);

        // PENDING — must NOT be included in balance
        History pending = History.builder()
                .currency(currency).sum(BigDecimal.valueOf(500.0)).type(ActionType.INPUT)
                .status(HistoryStatus.PENDING).client(testEmployee)
                .bankRequisites(bankRequisites).build();
        historyRepository.save(pending);

        entityManager.flush();
        entityManager.clear();

        CollectionForm<BankAccountForm> result = historyService.getClientBankAccount(testEmployee);

        Collection<BankAccountForm> list = result.getCollection();
        assertThat(list).isNotEmpty();

        // BankAccountForm.sum is a formatted String (e.g., "1,000") — strip non-numeric chars before parsing
        String sumStr = list.iterator().next().getSum();
        double parsed = Double.parseDouble(sumStr.replaceAll("[^\\d.]", ""));
        assertThat(parsed).isEqualTo(1000.0);
    }

    @Test
    void getClientPurseAccount_shouldAggregateOnlyExecutedCryptoRecords() {
        // EXECUTED crypto record — included in sum
        History executed = History.builder()
                .currency(currency).sum(BigDecimal.valueOf(2.5)).type(ActionType.CRYPTO_INPUT)
                .status(HistoryStatus.EXECUTED).client(testEmployee)
                .purseRequisites(cryptoRequisites).build();
        historyRepository.save(executed);

        // BLOCKED — must NOT be included in sum
        History blocked = History.builder()
                .currency(currency).sum(BigDecimal.valueOf(1.0)).type(ActionType.CRYPTO_INPUT)
                .status(HistoryStatus.BLOCKED).client(testEmployee)
                .purseRequisites(cryptoRequisites).build();
        historyRepository.save(blocked);

        entityManager.flush();
        entityManager.clear();

        CollectionForm<BankAccountForm> result = historyService.getClientPurseAccount(testEmployee);

        Collection<BankAccountForm> list = result.getCollection();
        assertThat(list).isNotEmpty();

        String sumStr = list.iterator().next().getSum();
        double parsed = Double.parseDouble(sumStr.replaceAll("[^\\d.]", ""));
        assertThat(parsed).isEqualTo(2.5);
    }
}
