package kg.addtech.brokersclient.repository;

import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.QEmployee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;

import jakarta.validation.constraints.NotNull;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long>,
        QuerydslPredicateExecutor<Employee>, QuerydslBinderCustomizer<QEmployee> {

    @Override
    default void customize(@NotNull QuerydslBindings bindings, @NotNull QEmployee root) {
        bindings.bind(root.qRole).all((stringPath, collection) ->
                Optional.ofNullable(root.roles.any().code.in(collection)));
    }

    Employee findByEmail(String inn);

    Employee findByEmailOrPhone(String email, String phone);

    Employee findByPhone(String phone);

}
