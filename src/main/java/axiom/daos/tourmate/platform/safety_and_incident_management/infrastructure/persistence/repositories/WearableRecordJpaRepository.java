package axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories;

import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.WearableRecordJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WearableRecordJpaRepository extends JpaRepository<WearableRecordJpaEntity, Long> {
    List<WearableRecordJpaEntity> findAllByExpeditionId(Long expeditionId);
}