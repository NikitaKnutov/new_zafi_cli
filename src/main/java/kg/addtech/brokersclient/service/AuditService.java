package kg.addtech.brokersclient.service;

import kg.addtech.brokersclient.entity.audit.RevEntity;
import kg.addtech.brokersclient.entity.base.BaseEntity;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionNumber;
import org.hibernate.envers.RevisionTimestamp;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.AnnotationRevisionMetadata;
import org.springframework.data.history.Revision;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис для работы с аудитом сущностей.
 * Использует Hibernate Envers для отслеживания истории изменений.
 */
@Service
@Transactional
public class AuditService {

    // @PersistenceContext resolves the primary JPA EntityManager unambiguously.
    // @Autowired would fail in Spring 5.3 + Envers because two SharedEntityManagerCreator
    // beans are registered and Spring cannot choose between them.
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Возвращает страницу ревизий для указанной сущности.
     *
     * @param id       идентификатор сущности
     * @param aClass   класс сущности
     * @param pageable параметры пагинации
     * @param <E>      тип сущности
     * @return страница ревизий с историей изменений
     */
    public <E extends BaseEntity> Page<Revision<Long, E>> find(Long id, Class<E> aClass, Pageable pageable) {
        AuditReader reader = AuditReaderFactory.get(entityManager);

        List<Number> numbers = reader.getRevisions(aClass, id);
        List<Number> slice = limit(numbers, pageable);
        List<Revision<Long, E>> list = toRevisions(slice, aClass, id, reader);

        return new PageImpl<>(list, pageable, numbers.size());
    }

    /**
     * Преобразует сущность и информацию о ревизии в объект {@link Revision}.
     *
     * @param entity сущность
     * @param rev    информация о ревизии
     * @param <E>    тип сущности
     * @return объект ревизии
     */
    private <E> Revision<Long, E> toRevision(E entity, RevEntity rev) {
        AnnotationRevisionMetadata<Long> metadata = new AnnotationRevisionMetadata<>(rev, RevisionNumber.class, RevisionTimestamp.class);

        return Revision.of(metadata, entity);
    }

    /**
     * Преобразует список номеров ревизий в список объектов {@link Revision}.
     *
     * @param numbers     номера ревизий
     * @param entityClass класс сущности
     * @param entityId    идентификатор сущности
     * @param auditReader аудит-ридер Envers
     * @param <E>         тип сущности
     * @return список ревизий, отсортированный в обратном порядке
     */
    private <E> List<Revision<Long, E>> toRevisions(
            List<Number> numbers,
            Class<E> entityClass,
            Long entityId,
            AuditReader auditReader) {

        if (numbers.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Number, RevEntity> revisions = auditReader.findRevisions(RevEntity.class, new HashSet<>(numbers));

        return revisions.entrySet()
                .stream()
                .map(entry -> {
                    E entity = auditReader.find(entityClass, entityId, entry.getKey());
                    return toRevision(entity, entry.getValue());
                })
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
    }

    /**
     * Ограничивает список номеров ревизий согласно параметрам пагинации.
     *
     * @param revNumbers номера ревизий
     * @param pageable   параметры пагинации
     * @return подсписок номеров ревизий для текущей страницы
     */
    private List<Number> limit(List<Number> revNumbers, Pageable pageable) {
        revNumbers.sort(Collections.reverseOrder());
        if (pageable.getOffset() > revNumbers.size()) {
            return Collections.emptyList();
        }

        long upperBound = pageable.getOffset() + pageable.getPageSize();
        upperBound = upperBound > revNumbers.size() ? revNumbers.size() : upperBound;

        return revNumbers.subList((int) pageable.getOffset(), (int) upperBound);
    }
}