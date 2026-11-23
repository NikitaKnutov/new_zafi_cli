package kg.addtech.brokersclient.entity.requisites;

import kg.addtech.brokersclient.component.Selectable;
import kg.addtech.brokersclient.entity.base.AuditedEntity;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

@Entity
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CryptoRequisites extends AuditedEntity implements Selectable {

    @NotNull
    String addressCrypto;

    @NotNull
    @JoinColumn(name = "network")
    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference network;

    @NotNull
    @JoinColumn(name = "crypto_type")
    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = NOT_AUDITED)
    CommonReference cryptoType;

    String comment;

    @NotAudited
    @ManyToMany
    @JoinTable(name = "m2m_purse_currency",
            joinColumns = {@JoinColumn(name = "purse_id")},
            inverseJoinColumns = {@JoinColumn(name = "currency_id")})
    private Set<CommonReference> currency;


    @Override
    public String getSelectorId() {
        return this.getId().toString();
    }

    @Override
    public String getSelectorTitle() {
        return String.join(" ", this.addressCrypto.toString(), comment);
    }
}
