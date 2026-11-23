package kg.addtech.brokersclient.repository.requisites;

import kg.addtech.brokersclient.entity.requisites.BankRequisites;
import kg.addtech.brokersclient.entity.requisites.QBankRequisites;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public interface BankRequisitesRepository extends JpaRepository<BankRequisites, Long>,
        QuerydslPredicateExecutor<BankRequisites>, QuerydslBinderCustomizer<QBankRequisites> {

    @Override
    default void customize(@NotNull QuerydslBindings bindings, @NotNull QBankRequisites root) {

    }

    List<BankRequisites> findAllByCreatedById(Long employeeId);
}
