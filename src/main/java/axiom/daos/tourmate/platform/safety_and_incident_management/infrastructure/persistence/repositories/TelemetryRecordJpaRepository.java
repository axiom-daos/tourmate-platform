package axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories;

import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.TelemetryRecordJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TelemetryRecordJpaRepository extends JpaRepository<TelemetryRecordJpaEntity, Long> {
    List<TelemetryRecordJpaEntity> findAllByExpeditionId(Long expeditionId);
}