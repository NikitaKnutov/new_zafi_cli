package kg.addtech.brokersclient.service.requisites;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.form.requisites.BankRequisitesForm;
import kg.addtech.brokersclient.repository.requisites.BankRequisitesRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BankRequisitesServiceTest {

    @Mock
    private BankRequisitesRepository repository;

    @InjectMocks
    private BankRequisitesService service;

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void create_shouldMapFormFieldsAndSave() {
        BankRequisitesForm form = new BankRequisitesForm();
        form.setCurrentAccount("40817810099910004312");
        form.setBankName("Test Bank");
        form.setBiq(44525225L); // Long, NOT String
        Employee employee = new Employee();

        BankRequisites saved = new BankRequisites();
        when(repository.save(any(BankRequisites.class))).thenReturn(saved);

        BankRequisites result = service.create(form, employee);

        ArgumentCaptor<BankRequisites> captor = ArgumentCaptor.forClass(BankRequisites.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getCurrentAccount()).isEqualTo("40817810099910004312");
        assertThat(captor.getValue().getBankName()).isEqualTo("Test Bank");
        assertThat(captor.getValue().getBiq()).isEqualTo(44525225L);
        assertThat(result).isSameAs(saved);
    }

    @Test
    void currentAccount_shouldAllowTwentyDigitAccountNumber() {
        BankRequisitesForm form = new BankRequisitesForm();
        form.setCurrentAccount("40817810099910004312");

        assertThat(validator.validateProperty(form, "currentAccount")).isEmpty();
    }

    @Test
    void currentAccount_shouldRejectValuesLongerThanColumnLimit() {
        BankRequisitesForm form = new BankRequisitesForm();
        form.setCurrentAccount("1".repeat(256));

        assertThat(validator.validateProperty(form, "currentAccount")).isNotEmpty();
    }

    @Test
    void findAll_shouldAddEmployeeIdPredicateToQuery() {
        Employee employee = new Employee();
        ReflectionTestUtils.setField(employee, "id", 42L);
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findAll(any(Predicate.class), eq(pageable))).thenReturn(Page.empty());

        service.findAll(null, pageable, employee);

        ArgumentCaptor<Predicate> captor = ArgumentCaptor.forClass(Predicate.class);
        verify(repository).findAll(captor.capture(), eq(pageable));
        assertThat(captor.getValue().toString()).contains("42");
    }

    @Test
    void brokersRequisites_shouldFilterByAdminRoleCode() {
        Employee employee = new Employee();
        ReflectionTestUtils.setField(employee, "id", 1L);
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findAll(any(Predicate.class), eq(pageable))).thenReturn(Page.empty());

        service.brokersRequisites(null, pageable, employee);

        ArgumentCaptor<Predicate> captor = ArgumentCaptor.forClass(Predicate.class);
        verify(repository).findAll(captor.capture(), eq(pageable));
        assertThat(captor.getValue().toString()).contains("ROLE_ADMIN");
    }

    @Test
    void edit_shouldUpdateAllFieldsAndSave() {
        BankRequisites requisites = new BankRequisites();
        BankRequisitesForm form = new BankRequisitesForm();
        form.setCurrentAccount("UPDATED_ACCOUNT");
        form.setBankName("Updated Bank");
        Employee employee = new Employee();

        when(repository.save(any(BankRequisites.class))).thenReturn(requisites);

        service.edit(requisites, form, employee);

        assertThat(requisites.getCurrentAccount()).isEqualTo("UPDATED_ACCOUNT");
        assertThat(requisites.getBankName()).isEqualTo("Updated Bank");
        verify(repository).save(requisites);
    }
}
