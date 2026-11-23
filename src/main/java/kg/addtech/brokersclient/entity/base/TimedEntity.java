package kg.addtech.brokersclient.entity.base;

import kg.addtech.brokersclient.util.TimeHelper;
import lombok.Getter;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Audited
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class TimedEntity extends BaseEntity {

    private static final long serialVersionUID = -4557407080977729393L;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public String getCreatedAtFormatted() {
        return createdAt.format(TimeHelper.DATE_TIME_FORMATTER);
    }

    public String getUpdatedAtFormatted() {
        return Objects.nonNull(updatedAt) ? updatedAt.format(TimeHelper.DATE_TIME_FORMATTER) : "";
    }

}
