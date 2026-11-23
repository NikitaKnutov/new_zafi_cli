package kg.addtech.brokersclient.service.integration;

import kg.addtech.brokersclient.AbstractIntegrationTest;
import kg.addtech.brokersclient.entity.Commission;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.entity.projection.BrokerCommissionView;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.security.SecurityRole;
import kg.addtech.brokersclient.form.CommissionForm;
import kg.addtech.brokersclient.repository.CommissionRepository;
import kg.addtech.brokersclient.repository.reference.CommonReferenceRepository;
import kg.addtech.brokersclient.service.CommissionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CommissionServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CommissionService commissionService;
    @Autowired
    private CommissionRepository commissionRepository;
    @Autowired
    private CommonReferenceRepository commonReferenceRepository;
    @PersistenceContext
    private EntityManager entityManager;

    private CommonReference currency;
    private CommonReference executedStatus;
    private CommonReference commissionType;
    private BankRequisites brokerBankRequisites;
    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        // EXECUTED status from Flyway (output status — code="EXECUTED", type_id=1)
        executedStatus = commonReferenceRepository.findAll().stream()
                .filter(r -> "EXECUTED".equals(r.getCode()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("EXECUTED status not found in Flyway"));

        // Any available CommonReference as currency FK — valid FK satisfies DB constraint.
        // Flyway may not insert dedicated currency rows, so use the first available row.
        currency = commonReferenceRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No ref_common_reference rows found from Flyway"));

        // Commission type from Flyway: must use code='1' because the aggregation SQL uses
        // CASE WHEN t.code = '1' THEN c.commission_sum ELSE 0 END
        commissionType = commonReferenceRepository.findAll().stream()
                .filter(r -> "1".equals(r.getCode()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Commission type with code='1' not found in Flyway"));

        SecurityRole adminRole = entityManager.createQuery(
                        "SELECT r FROM SecurityRole r WHERE r.code = 'ROLE_ADMIN'", SecurityRole.class)
                .getSingleResult();

        // Active employee status: code="2", type_id=1 (from Flyway)
        CommonReference activeStatus = commonReferenceRepository.findAll().stream()
                .filter(r -> "2".equals(r.getCode()) && r.getType() != null && r.getType().getId().equals(1L))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Active status (code=2, type_id=1) not in Flyway"));

        testEmployee = new Employee();
        testEmployee.setEmail("commission-test@example.com");
        testEmployee.setPassword("test");
        testEmployee.setPhone("0000000000");
        testEmployee.setFullName("Commission Tester");
        testEmployee.setStatus(activeStatus);
        testEmployee.setRole(adminRole);
        testEmployee.setRoles(new HashSet<>());
        entityManager.persist(testEmployee);
        entityManager.flush();

        // Set up Spring Security context so AuditorAware can populate created_by (NOT NULL)
        // on Commission entities during commissionService.create() saves.
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(testEmployee, null, Collections.emptyList()));

        // Insert bank_requisites via native SQL to bypass @NotNull bean validation on entity fields.
        // Use the same column set as HistoryServiceIntegrationTest to match the DB schema exactly.
        Number bankId = (Number) entityManager.createNativeQuery(
                        "INSERT INTO bank_requisites " +
                                "(created_at, created_by, current_account, biq, bank_name, swift_code, country, city, street, building, office, status) " +
                                "VALUES (now(), :createdBy, 'BROKER_ACC_001', 999999, 'Broker Bank', 'BROKERSWIFT', 'KG', 'Bishkek', 'Broker St', '1', '1', true) " +
                                "RETURNING id")
                .setParameter("createdBy", testEmployee.getId())
                .getSingleResult();
        brokerBankRequisites = entityManager.find(BankRequisites.class, bankId.longValue());

        entityManager.flush();
    }

    @AfterEach
    void tearDown() {
        // Clear security context after each test to avoid leaking authentication state
        SecurityContextHolder.clearContext();
    }

    /**
     * Insert Output via native SQL to bypass NOT NULL DB constraints
     * (contract_number, bill, attachment_id) that have no @NotNull on the JPA entity.
     * broker_bank_details_id NOT NULL was dropped in a later migration, so it can be null.
     */
    private Output buildExecutedOutput() {
        // attachment is NOT NULL in the DB schema; insert a minimal row first
        Number attachmentId = (Number) entityManager.createNativeQuery(
                        "INSERT INTO attachment (created_at, original_filename, file_location, uid) " +
                                "VALUES (now(), 'test.pdf', '/test/test.pdf', 'test-uid') RETURNING id")
                .getSingleResult();

        Number outputId = (Number) entityManager.createNativeQuery(
                        "INSERT INTO output " +
                                "(created_at, created_by, contract_number, bill, sum, currency_id, status_id, type, broker_bank_requisites, attachment_id) " +
                                "VALUES (now(), :createdBy, 'CONTRACT-001', 'BILL-001', 1000.0, :currencyId, :statusId, 'OUTPUT', :brokerBankId, :attachmentId) " +
                                "RETURNING id")
                .setParameter("createdBy", testEmployee.getId())
                .setParameter("currencyId", currency.getId())
                .setParameter("statusId", executedStatus.getId())
                .setParameter("brokerBankId", brokerBankRequisites.getId())
                .setParameter("attachmentId", attachmentId.longValue())
                .getSingleResult();
        entityManager.flush();
        return entityManager.find(Output.class, outputId.longValue());
    }

    @Test
    void create_shouldPersistCommissionsLinkedToOutput() {
        Output output = buildExecutedOutput();

        CommissionForm form = new CommissionForm();
        form.setType(commissionType);
        form.setPercent(2.0);
        form.setCommissionSum(String.valueOf(20.0));
        form.setComment("broker fee");
        form.setBrokersCommission(true);

        commissionService.create(output, List.of(form));
        entityManager.flush();

        List<Commission> saved = commissionRepository.findAll();
        assertThat(saved).hasSize(1);
        assertThat(saved.get(0).getOutput().getId()).isEqualTo(output.getId());
        assertThat(saved.get(0).getBrokersCommission()).isTrue();
    }

    @Test
    void getAllBrokerCommissions_shouldAggregateByRequisitesAndCurrency() {
        Output output = buildExecutedOutput();

        CommissionForm form = new CommissionForm();
        form.setType(commissionType);
        form.setPercent(2.0);
        form.setCommissionSum(String.valueOf(20.0));
        form.setComment("broker fee");
        form.setBrokersCommission(true);
        commissionService.create(output, List.of(form));

        entityManager.flush();
        entityManager.clear();

        List<BrokerCommissionView> result = commissionService.getAllBrokerCommissions();

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getAmount()).isNotNull();
        assertThat(result.get(0).getAmount().doubleValue()).isEqualTo(20.0);
    }

    @Test
    void getAllBrokerCommissions_shouldExcludeNonBrokerCommissions() {
        Output output = buildExecutedOutput();

        CommissionForm form = new CommissionForm();
        form.setType(commissionType);
        form.setPercent(1.0);
        form.setCommissionSum(String.valueOf(10.0));
        form.setComment("other fee");
        form.setBrokersCommission(false); // excluded by WHERE c.brokers_commission = true
        commissionService.create(output, List.of(form));

        entityManager.flush();
        entityManager.clear();

        List<BrokerCommissionView> result = commissionService.getAllBrokerCommissions();
        assertThat(result).isEmpty();
    }
}
