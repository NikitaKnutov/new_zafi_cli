package kg.addtech.brokersclient.repository.reference;

import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.reference.QCommonReference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;

import jakarta.validation.constraints.NotNull;

public interface CommonReferenceRepository extends JpaRepository<CommonReference, Long>,
        QuerydslPredicateExecutor<CommonReference>, QuerydslBinderCustomizer<QCommonReference> {

    @Override
    default void customize(@NotNull QuerydslBindings bindings, @NotNull QCommonReference root) {
        bindings.bind(root.q).first((path, value) ->
                root.code.containsIgnoreCase(value).or(root.title.containsIgnoreCase(value)));
    }

}
