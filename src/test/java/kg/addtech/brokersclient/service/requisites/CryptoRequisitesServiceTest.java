package kg.addtech.brokersclient.service.requisites;

import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.form.requisites.CryptoRequisitesForm;
import kg.addtech.brokersclient.repository.requisites.CryptoRequisitesRepository;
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
class CryptoRequisitesServiceTest {

    @Mock
    private CryptoRequisitesRepository repository;

    @InjectMocks
    private CryptoRequisitesService service;

    @Test
    void create_shouldMapFormFieldsAndSave() {
        CryptoRequisitesForm form = new CryptoRequisitesForm();
        form.setAddressCrypto("0xABCDEF1234567890");
        Employee employee = new Employee();

        CryptoRequisites saved = new CryptoRequisites();
        when(repository.save(any(CryptoRequisites.class))).thenReturn(saved);

        CryptoRequisites result = service.create(form, employee);

        ArgumentCaptor<CryptoRequisites> captor = ArgumentCaptor.forClass(CryptoRequisites.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getAddressCrypto()).isEqualTo("0xABCDEF1234567890");
        assertThat(result).isSameAs(saved);
    }

    @Test
    void findAll_shouldAddEmployeeIdPredicateToQuery() {
        Employee employee = new Employee();
        ReflectionTestUtils.setField(employee, "id", 7L);
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findAll(any(Predicate.class), eq(pageable))).thenReturn(Page.empty());

        service.findAll(null, pageable, employee);

        ArgumentCaptor<Predicate> captor = ArgumentCaptor.forClass(Predicate.class);
        verify(repository).findAll(captor.capture(), eq(pageable));
        assertThat(captor.getValue().toString()).contains("7");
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
}
