package kg.addtech.brokersclient.mapper;

import kg.addtech.brokersclient.dto.AttachmentDto;
import kg.addtech.brokersclient.entity.Attachment;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

class AttachmentMapperTest {

    private final AttachmentMapper mapper = new AttachmentMapperImpl();

    @Test
    void toDto_mapsFieldsCorrectly() throws Exception {
        Attachment attachment = Attachment.builder()
                .uid("abc-uid")
                .originalFilename("photo.jpg")
                .fileLocation("/tmp/photo.jpg")
                .build();
        Field idField = Class.forName("kg.addtech.brokersclient.entity.base.BaseEntity").getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(attachment, 42L);

        AttachmentDto dto = mapper.toDto(attachment);

        assertEquals(42L, dto.getId());
        assertEquals("abc-uid", dto.getUid());
        assertEquals("photo.jpg", dto.getOriginalFilename());
    }

    @Test
    void toDto_nullInput_returnsNull() {
        assertNull(mapper.toDto(null));
    }
}
