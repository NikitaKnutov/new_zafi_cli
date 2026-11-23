package kg.addtech.brokersclient.repository.security;


import kg.addtech.brokersclient.entity.security.QSecuritySidebar;
import kg.addtech.brokersclient.entity.security.SecuritySidebar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;

import jakarta.validation.constraints.NotNull;

public interface SecuritySidebarRepository extends JpaRepository<SecuritySidebar, Long>,
        QuerydslPredicateExecutor<SecuritySidebar>, QuerydslBinderCustomizer<QSecuritySidebar> {

    @Override
    default void customize(@NotNull QuerydslBindings bindings, @NotNull QSecuritySidebar root) {
    }

}
