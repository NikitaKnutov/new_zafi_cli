package kg.addtech.brokersclient.repository;

import kg.addtech.brokersclient.entity.Attachment;
import kg.addtech.brokersclient.entity.QAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;

import jakarta.validation.constraints.NotNull;

public interface AttachmentRepository extends JpaRepository<Attachment, Long>,
        QuerydslPredicateExecutor<Attachment>, QuerydslBinderCustomizer<QAttachment> {

    @Override
    default void customize(@NotNull QuerydslBindings bindings, @NotNull QAttachment root) {

    }


    Attachment findByUid(String uid);
}
