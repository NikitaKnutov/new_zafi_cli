package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.configuration.property.StorageProperties;
import kg.addtech.brokersclient.dto.AttachmentDto;
import kg.addtech.brokersclient.entity.Attachment;
import kg.addtech.brokersclient.exception.NotImplementedException;
import kg.addtech.brokersclient.form.AttachmentForm;
import kg.addtech.brokersclient.mapper.AttachmentMapper;
import kg.addtech.brokersclient.repository.AttachmentRepository;
import kg.addtech.brokersclient.service.crud.AbstractCrudService;
import kg.addtech.brokersclient.storage.StorageService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import java.util.Objects;
import java.util.UUID;

/**
 * Сервис для управления вложениями (файлами).
 * Обеспечивает загрузку, сохранение и поиск файловых вложений.
 */
@Service
public class AttachmentService extends AbstractCrudService<AttachmentForm, Attachment> {

    private final StorageService storageService;
    private final StorageProperties storageProperties;
    private final AttachmentRepository attachmentRepository;
    private final AttachmentMapper attachmentMapper;

    /**
     * Создаёт экземпляр сервиса вложений.
     *
     * @param repository           репозиторий вложений
     * @param predicateExecutor    исполнитель Querydsl-предикатов
     * @param storageService       сервис файлового хранилища
     * @param storageProperties    настройки хранилища
     * @param attachmentRepository репозиторий вложений
     * @param attachmentMapper     маппер вложений
     */
    public AttachmentService(
            JpaRepository<Attachment, Long> repository,
            QuerydslPredicateExecutor<Attachment> predicateExecutor,
            StorageService storageService,
            StorageProperties storageProperties,
            AttachmentRepository attachmentRepository,
            AttachmentMapper attachmentMapper) {
        super(repository, predicateExecutor);
        this.storageService = storageService;
        this.storageProperties = storageProperties;
        this.attachmentRepository = attachmentRepository;
        this.attachmentMapper = attachmentMapper;
    }

    /**
     * Создаёт новое вложение из данных формы.
     * Сохраняет файл в хранилище и создаёт запись в базе данных.
     *
     * @param form форма с файлом и описанием
     * @return созданное вложение или {@code null}, если файл отсутствует
     */
    @Override
    public Attachment create(AttachmentForm form) {
        if (Objects.isNull(form) || Objects.isNull(form.getFile()) || form.getFile().isEmpty())
            return null;
        String uid = UUID.randomUUID().toString();
        storageService.store(form.getFile(), uid);
        return save(
                Attachment.builder()
                        .originalFilename(form.getFile().getOriginalFilename())
                        .fileLocation(String.format("%s/%s", storageProperties.getLocation(), uid))
                        .uid(uid)
                        .description(form.getDescription())
                        .build()
        );
    }

    /**
     * Обновление вложений не поддерживается.
     *
     * @param attachmentForm форма с данными
     * @param attachment     вложение для обновления
     * @return никогда не возвращает значение
     * @throws NotImplementedException всегда
     */
    @Override
    public Attachment update(AttachmentForm attachmentForm, Attachment attachment) {
        throw new NotImplementedException();
    }

    /**
     * Находит вложение по уникальному идентификатору (UID).
     *
     * @param uid уникальный идентификатор вложения
     * @return DTO вложения
     * @throws EntityNotFoundException если вложение не найдено
     */
    @Transactional(readOnly = true)
    public AttachmentDto findByUid(String uid) {
        Attachment attachment = attachmentRepository.findByUid(uid);
        if (attachment == null) {
            throw new EntityNotFoundException("Attachment not found: " + uid);
        }
        return attachmentMapper.toDto(attachment);
    }

    /**
     * Находит вложение по идентификатору.
     *
     * @param id идентификатор вложения
     * @return DTO вложения
     * @throws EntityNotFoundException если вложение не найдено
     */
    @Transactional(readOnly = true)
    public AttachmentDto findById(Long id) {
        Attachment attachment = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Attachment not found: " + id));
        return attachmentMapper.toDto(attachment);
    }
}
