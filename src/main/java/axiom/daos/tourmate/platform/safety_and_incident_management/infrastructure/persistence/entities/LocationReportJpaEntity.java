package axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities;

import axiom.daos.tourmate.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "location_reports")
public class LocationReportJpaEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "expedition_id")
    private Long expeditionId;

    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "distance_from_route_meters")
    private Double distanceFromRouteMeters;

    @Column(name = "heart_rate")
    private Integer heartRate;

    @Column(name = "blood_oxygen")
    private Integer bloodOxygen;

    @Column(length = 32)
    private String connectivity;

    @Column(name = "last_sync_at")
    private Instant lastSyncAt;
}