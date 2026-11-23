package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.entity.Attachment;
import kg.addtech.brokersclient.repository.AttachmentRepository;
import kg.addtech.brokersclient.storage.StorageService;
import org.junit.jupiter.api.Test;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class AttachmentServiceTest {

    @Test
    void create_shouldReturnNullWhenFormIsMissing() {
        AttachmentService service = new AttachmentService(
                mock(AttachmentRepository.class),
                mockPredicateExecutor(),
                mock(StorageService.class),
                null,
                mock(AttachmentRepository.class),
                null
        );

        assertThat(service.create(null)).isNull();
    }

    @SuppressWarnings("unchecked")
    private QuerydslPredicateExecutor<Attachment> mockPredicateExecutor() {
        return (QuerydslPredicateExecutor<Attachment>) mock(QuerydslPredicateExecutor.class);
    }
}
