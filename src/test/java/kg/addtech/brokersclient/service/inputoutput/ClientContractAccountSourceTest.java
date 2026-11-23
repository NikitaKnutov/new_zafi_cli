package kg.addtech.brokersclient.service.inputoutput;

import kg.addtech.brokersclient.assembler.datatable.inputoutput.InputResourceAssembler;
import kg.addtech.brokersclient.assembler.datatable.inputoutput.OutputResourceAssembler;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.History;
import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.form.inputoutput.CryptoInputForm;
import kg.addtech.brokersclient.form.inputoutput.CryptoOutputForm;
import kg.addtech.brokersclient.form.inputoutput.InputForm;
import kg.addtech.brokersclient.form.inputoutput.OutputForm;
import kg.addtech.brokersclient.repository.inputoutput.InputRepository;
import kg.addtech.brokersclient.repository.inputoutput.OutputRepository;
import kg.addtech.brokersclient.service.AttachmentService;
import kg.addtech.brokersclient.service.CommissionService;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.reference.CommonReferenceService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ClientContractAccountSourceTest {

    private final CommonReferenceService referenceService = mock(CommonReferenceService.class);
    private final HistoryService historyService = mock(HistoryService.class);

    ClientContractAccountSourceTest() {
        when(referenceService.findByTypeIdAndCode(1L, "NEW")).thenReturn(new CommonReference());
    }

    @Test
    void inputCreate_shouldUseClientContractAndAccount() {
        InputRepository repository = mock(InputRepository.class);
        when(repository.save(any(Input.class))).thenAnswer(invocation -> invocation.getArgument(0));
        InputService service = new InputService(
                repository,
                referenceService,
                historyService,
                mock(InputResourceAssembler.class)
        );

        Input created = service.create(new InputForm()
                .setContractNumber("FORM-CONTRACT")
                .setBill("FORM-ACCOUNT"), client());

        assertThat(created.getContractNumber()).isEqualTo("CLIENT-CONTRACT");
        assertThat(created.getBill()).isEqualTo("CLIENT-ACCOUNT");
    }

    @Test
    void inputCreate_shouldPersistEmptyContractAndAccountWhenClientFieldsAreMissing() {
        InputRepository repository = mock(InputRepository.class);
        when(repository.save(any(Input.class))).thenAnswer(invocation -> invocation.getArgument(0));
        InputService service = new InputService(
                repository,
                referenceService,
                historyService,
                mock(InputResourceAssembler.class)
        );

        Input created = service.create(new InputForm(), new Employee());

        assertThat(created.getContractNumber()).isEmpty();
        assertThat(created.getBill()).isEmpty();
    }

    @Test
    void outputCreate_shouldUseClientContractAndAccount() {
        OutputRepository repository = mock(OutputRepository.class);
        when(repository.save(any(Output.class))).thenAnswer(invocation -> invocation.getArgument(0));
        OutputService service = new OutputService(
                repository,
                mock(AttachmentService.class),
                referenceService,
                historyService,
                mock(CommissionService.class),
                mock(OutputResourceAssembler.class)
        );

        Output created = service.create(new OutputForm()
                .setContractNumber("FORM-CONTRACT")
                .setBill("FORM-ACCOUNT"), client());

        assertThat(created.getContractNumber()).isEqualTo("CLIENT-CONTRACT");
        assertThat(created.getBill()).isEqualTo("CLIENT-ACCOUNT");
    }

    @Test
    void outputCreate_shouldPersistEmptyContractAndAccountWhenClientFieldsAreMissing() {
        OutputRepository repository = mock(OutputRepository.class);
        when(repository.save(any(Output.class))).thenAnswer(invocation -> invocation.getArgument(0));
        AttachmentService attachmentService = mock(AttachmentService.class);
        OutputService service = new OutputService(
                repository,
                attachmentService,
                referenceService,
                historyService,
                mock(CommissionService.class),
                mock(OutputResourceAssembler.class)
        );

        Output created = service.create(new OutputForm(), new Employee());

        assertThat(created.getContractNumber()).isEmpty();
        assertThat(created.getBill()).isEmpty();
        assertThat(created.getAttachment()).isNull();
    }

    @Test
    void cryptoInputCreate_shouldUseClientContractAndAccount() {
        InputRepository repository = mock(InputRepository.class);
        when(repository.save(any(Input.class))).thenAnswer(invocation -> invocation.getArgument(0));
        CryptoInputService service = new CryptoInputService(
                repository,
                referenceService,
                historyService,
                mock(InputResourceAssembler.class)
        );

        Input created = service.create(new CryptoInputForm()
                .setContractNumber("FORM-CONTRACT")
                .setBill("FORM-ACCOUNT"), client());

        assertThat(created.getContractNumber()).isEqualTo("CLIENT-CONTRACT");
        assertThat(created.getBill()).isEqualTo("CLIENT-ACCOUNT");
    }

    @Test
    void cryptoInputCreate_shouldPersistEmptyContractAndAccountWhenClientFieldsAreMissing() {
        InputRepository repository = mock(InputRepository.class);
        when(repository.save(any(Input.class))).thenAnswer(invocation -> invocation.getArgument(0));
        CryptoInputService service = new CryptoInputService(
                repository,
                referenceService,
                historyService,
                mock(InputResourceAssembler.class)
        );

        Input created = service.create(new CryptoInputForm(), new Employee());

        assertThat(created.getContractNumber()).isEmpty();
        assertThat(created.getBill()).isEmpty();
    }

    @Test
    void cryptoOutputCreate_shouldUseClientContractAndAccount() {
        OutputRepository repository = mock(OutputRepository.class);
        when(repository.save(any(Output.class))).thenAnswer(invocation -> invocation.getArgument(0));
        CryptoOutputService service = new CryptoOutputService(
                repository,
                mock(AttachmentService.class),
                referenceService,
                historyService,
                mock(OutputResourceAssembler.class)
        );

        Output created = service.create(new CryptoOutputForm()
                .setContractNumber("FORM-CONTRACT")
                .setBill("FORM-ACCOUNT"), client());

        assertThat(created.getContractNumber()).isEqualTo("CLIENT-CONTRACT");
        assertThat(created.getBill()).isEqualTo("CLIENT-ACCOUNT");
    }

    @Test
    void cryptoOutputCreate_shouldPersistEmptyContractAndAccountWhenClientFieldsAreMissing() {
        OutputRepository repository = mock(OutputRepository.class);
        when(repository.save(any(Output.class))).thenAnswer(invocation -> invocation.getArgument(0));
        AttachmentService attachmentService = mock(AttachmentService.class);
        CryptoOutputService service = new CryptoOutputService(
                repository,
                attachmentService,
                referenceService,
                historyService,
                mock(OutputResourceAssembler.class)
        );

        Output created = service.create(new CryptoOutputForm(), new Employee());

        assertThat(created.getContractNumber()).isEmpty();
        assertThat(created.getBill()).isEmpty();
        assertThat(created.getAttachment()).isNull();
    }

    @Test
    void cryptoOutputEdit_shouldSyncHistoryClientPurse() {
        OutputRepository repository = mock(OutputRepository.class);
        when(repository.save(any(Output.class))).thenAnswer(invocation -> invocation.getArgument(0));
        CryptoOutputService service = new CryptoOutputService(
                repository,
                mock(AttachmentService.class),
                referenceService,
                historyService,
                mock(OutputResourceAssembler.class)
        );
        CryptoRequisites originalClientPurse = new CryptoRequisites();
        CryptoRequisites editedClientPurse = new CryptoRequisites();
        CryptoRequisites editedBrokerPurse = new CryptoRequisites();
        History history = History.builder()
                .purseRequisites(originalClientPurse)
                .build();
        Output entity = new Output();
        entity.setHistory(history);

        service.edit(new CryptoOutputForm()
                .setClientPurse(editedClientPurse)
                .setPurse(editedBrokerPurse), entity);

        assertThat(entity.getPurseRequisites()).isSameAs(editedClientPurse);
        assertThat(entity.getHistory().getPurseRequisites()).isSameAs(editedClientPurse);
        assertThat(entity.getHistory().getBrokerPurseRequisites()).isSameAs(editedBrokerPurse);
    }

    private Employee client() {
        return new Employee()
                .setContractNumber("CLIENT-CONTRACT")
                .setPersonalAccountNumber("CLIENT-ACCOUNT");
    }
}
