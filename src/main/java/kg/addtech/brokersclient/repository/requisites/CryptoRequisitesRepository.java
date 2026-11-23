package kg.addtech.brokersclient.repository.requisites;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.requisites.CryptoRequisites;
import kg.addtech.brokersclient.entity.requisites.QCryptoRequisites;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public interface CryptoRequisitesRepository extends JpaRepository<CryptoRequisites, Long>,
        QuerydslPredicateExecutor<CryptoRequisites>, QuerydslBinderCustomizer<QCryptoRequisites> {

    @Override
    default void customize(@NotNull QuerydslBindings bindings, @NotNull QCryptoRequisites root) {

    }

    List<CryptoRequisites> findAllByCreatedBy(Employee employee);
}
