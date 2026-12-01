package axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.repositories;

import axiom.daos.tourmate.platform.tourmonitoring.domain.model.valueobjects.TourGuideId;
import axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.entities.ActiveTourPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActiveTourPersistenceRepository extends JpaRepository<ActiveTourPersistenceEntity, Long> {
    List<ActiveTourPersistenceEntity> findByTourGuideId(TourGuideId tourGuideId);
}
