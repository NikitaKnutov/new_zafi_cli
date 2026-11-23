package kg.addtech.brokersclient.mapper;

import kg.addtech.brokersclient.dto.AttachmentDto;
import kg.addtech.brokersclient.entity.Attachment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AttachmentMapper {
    AttachmentDto toDto(Attachment attachment);
}
