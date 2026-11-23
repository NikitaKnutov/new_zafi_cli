package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.entity.Commission;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.enumerated.ActionType;
import kg.addtech.brokersclient.form.CommissionForm;
import kg.addtech.brokersclient.repository.CommissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {

    @Mock
    private CommissionRepository commissionRepository;

    @InjectMocks
    private CommissionService service;

    private Output buildOutput() {
        Output output = new Output();
        output.setType(ActionType.OUTPUT);
        output.setCurrency(new CommonReference());
        return output;
    }

    private CommissionForm validForm(boolean brokersCommission) {
        CommissionForm form = new CommissionForm();
        form.setType(new CommonReference());
        form.setPercent(2.0);
        form.setCommissionSum(String.valueOf(20.0));
        form.setComment("test");
        form.setBrokersCommission(brokersCommission);
        return form;
    }

    @Test
    void create_shouldPersistOnlyNonNullCommissions() {
        CommissionForm valid = validForm(true);

        CommissionForm nullType = new CommissionForm();
        nullType.setPercent(2.0); // type is null — filtered out

        CommissionForm nullPercent = new CommissionForm();
        nullPercent.setType(new CommonReference()); // percent is null — filtered out

        service.create(buildOutput(), List.of(valid, nullType, nullPercent));

        ArgumentCaptor<List<Commission>> captor = ArgumentCaptor.forClass(List.class);
        verify(commissionRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).hasSize(1);
    }

    @Test
    void create_shouldCopyBrokersCommissionFlagFromForm() {
        CommissionForm brokerForm = validForm(true);
        CommissionForm otherForm = validForm(false);

        service.create(buildOutput(), List.of(brokerForm, otherForm));

        ArgumentCaptor<List<Commission>> captor = ArgumentCaptor.forClass(List.class);
        verify(commissionRepository).saveAll(captor.capture());
        List<Commission> saved = captor.getValue();
        assertThat(saved).hasSize(2);
        assertThat(saved.get(0).getBrokersCommission()).isTrue();
        assertThat(saved.get(1).getBrokersCommission()).isFalse();
    }

    @Test
    void create_shouldLinkCommissionsToOutput() {
        Output output = buildOutput();

        service.create(output, List.of(validForm(true)));

        ArgumentCaptor<List<Commission>> captor = ArgumentCaptor.forClass(List.class);
        verify(commissionRepository).saveAll(captor.capture());
        assertThat(captor.getValue().get(0).getOutput()).isSameAs(output);
        assertThat(captor.getValue().get(0).getCurrency()).isSameAs(output.getCurrency());
    }
}
