package axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories;

import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.IncidentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface IncidentJpaRepository extends JpaRepository<IncidentJpaEntity, Long> {
    Optional<IncidentJpaEntity> findByUuid(UUID uuid);
}