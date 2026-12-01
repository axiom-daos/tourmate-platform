package axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities;

import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.AlertStatus;
import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.AlertType;
import axiom.daos.tourmate.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "safety_alerts")
public class SafetyAlertJpaEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "expedition_id")
    private @Nullable Long expeditionId;

    @Column(name = "user_id")
    private @Nullable Long userId;

    @Column(name = "incident_id")
    private @Nullable Long incidentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AlertType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AlertStatus status;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "acknowledged_at")
    private @Nullable Instant acknowledgedAt;

    @Column(name = "resolved_at")
    private @Nullable Instant resolvedAt;

    public void acknowledge() {
        if (this.status == AlertStatus.RESOLVED) {
            throw new IllegalStateException("Resolved alerts cannot be acknowledged");
        }
        this.status = AlertStatus.ACKNOWLEDGED;
        this.acknowledgedAt = Instant.now();
    }

    public void resolve() {
        this.status = AlertStatus.RESOLVED;
        if (this.acknowledgedAt == null) {
            this.acknowledgedAt = Instant.now();
        }
        this.resolvedAt = Instant.now();
    }
}