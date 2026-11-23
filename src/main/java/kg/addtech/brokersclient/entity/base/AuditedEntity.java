package kg.addtech.brokersclient.entity.base;

import kg.addtech.brokersclient.entity.Employee;
import lombok.Getter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.EntityListeners;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;

@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditedEntity extends TimedEntity {

    private static final long serialVersionUID = -1509276355914518719L;

    @CreatedBy
    @ManyToOne
    @JoinColumn(name = "created_by")
    private Employee createdBy;

    @LastModifiedBy
    @ManyToOne
    @JoinColumn(name = "updated_by")
    private Employee updatedBy;

}
