package axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories;

import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.AlertStatus;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.SafetyAlertJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SafetyAlertJpaRepository extends JpaRepository<SafetyAlertJpaEntity, Long> {
    List<SafetyAlertJpaEntity> findAllByExpeditionId(Long expeditionId);
    List<SafetyAlertJpaEntity> findAllByStatus(AlertStatus status);
    List<SafetyAlertJpaEntity> findAllByExpeditionIdAndStatus(Long expeditionId, AlertStatus status);
}