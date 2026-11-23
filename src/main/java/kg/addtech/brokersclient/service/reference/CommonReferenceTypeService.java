package kg.addtech.brokersclient.service.reference;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import kg.addtech.brokersclient.entity.reference.CommonReferenceType;
import kg.addtech.brokersclient.repository.reference.CommonReferenceTypeRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import static kg.addtech.brokersclient.entity.reference.QCommonReferenceType.commonReferenceType;

/**
 * Сервис для работы с типами справочников.
 * Обеспечивает поиск типов справочников для их классификации.
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CommonReferenceTypeService {

    CommonReferenceTypeRepository commonReferenceTypeRepository;

    /**
     * Возвращает страницу типов справочников, исключая системный тип.
     *
     * @param predicate условие фильтрации
     * @param pageable  параметры пагинации
     * @return страница типов справочников
     */
    public Page<CommonReferenceType> findAll(Predicate predicate, Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder(predicate);
        builder.and(commonReferenceType.id.eq(1L).not());
        return commonReferenceTypeRepository.findAll(builder.getValue(), pageable);
    }
}
