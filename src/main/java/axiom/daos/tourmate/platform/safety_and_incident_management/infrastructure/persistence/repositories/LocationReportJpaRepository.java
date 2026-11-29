package axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories;

import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.LocationReportJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocationReportJpaRepository extends JpaRepository<LocationReportJpaEntity, Long> {
    List<LocationReportJpaEntity> findAllByExpeditionId(Long expeditionId);
}