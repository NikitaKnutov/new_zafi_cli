package kg.addtech.brokersclient.repository.inputoutput;

import kg.addtech.brokersclient.entity.inputoutput.Output;
import kg.addtech.brokersclient.entity.inputoutput.QOutput;
import com.querydsl.core.types.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;

import jakarta.validation.constraints.NotNull;

public interface OutputRepository extends JpaRepository<Output, Long>,
        QuerydslPredicateExecutor<Output>, QuerydslBinderCustomizer<QOutput> {

    @Override
    @EntityGraph(attributePaths = {
            "createdBy",
            "currency",
            "brokerBankRequisites",
            "purseRequisites",
            "status"
    })
    Page<Output> findAll(Predicate predicate, Pageable pageable);

    @Override
    default void customize(@NotNull QuerydslBindings bindings, @NotNull QOutput root) {

    }
}
