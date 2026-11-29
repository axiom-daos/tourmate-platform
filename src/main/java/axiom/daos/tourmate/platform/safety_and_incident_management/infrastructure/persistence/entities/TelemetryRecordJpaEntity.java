package axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities;

import axiom.daos.tourmate.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "telemetry_records")
public class TelemetryRecordJpaEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "expedition_id")
    private @Nullable Long expeditionId;

    @Column(name = "user_id")
    private @Nullable Long userId;

    @Column(name = "heart_rate")
    private @Nullable Integer heartRate;

    @Column(name = "blood_oxygen")
    private @Nullable Integer bloodOxygen;

    @Column(length = 32)
    private @Nullable String connectivity;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;
}