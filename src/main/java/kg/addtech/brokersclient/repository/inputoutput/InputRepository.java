package kg.addtech.brokersclient.repository.inputoutput;

import kg.addtech.brokersclient.entity.inputoutput.Input;
import kg.addtech.brokersclient.entity.inputoutput.QInput;
import com.querydsl.core.types.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;

import jakarta.validation.constraints.NotNull;

public interface InputRepository extends JpaRepository<Input, Long>,
        QuerydslPredicateExecutor<Input>, QuerydslBinderCustomizer<QInput> {

    @Override
    @EntityGraph(attributePaths = {
            "createdBy",
            "currency",
            "brokerBankRequisites",
            "purseRequisites",
            "status"
    })
    Page<Input> findAll(Predicate predicate, Pageable pageable);

    @Override
    default void customize(@NotNull QuerydslBindings bindings, @NotNull QInput root) {

    }
}
