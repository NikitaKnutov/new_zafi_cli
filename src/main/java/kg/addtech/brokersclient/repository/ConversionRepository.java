package kg.addtech.brokersclient.repository;

import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.entity.QConversion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;

import jakarta.validation.constraints.NotNull;

public interface ConversionRepository extends JpaRepository<Conversion, Long>,
        QuerydslPredicateExecutor<Conversion>, QuerydslBinderCustomizer<QConversion> {

    @Override
    default void customize(@NotNull QuerydslBindings bindings, @NotNull QConversion root) {
    }
}
