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
@Table(name = "wearable_records")
public class WearableRecordJpaEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "expedition_id")
    private @Nullable Long expeditionId;

    @Column(name = "user_id")
    private @Nullable Long userId;

    @Column(name = "device_serial", nullable = false, length = 120)
    private String deviceSerial;

    @Column(name = "battery_level")
    private @Nullable Integer batteryLevel;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "last_synced_at")
    private @Nullable Instant lastSyncedAt;
}