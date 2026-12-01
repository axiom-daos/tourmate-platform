package axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.repositories;

import axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.entities.TourGuidePersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TourGuidePersistenceRepository extends JpaRepository<TourGuidePersistenceEntity, Long> {
    boolean existsByUserId(Long userId);
}
