package axiom.daos.tourmate.platform.tour_management.infrastructure.persistence.jpa.repositories;

import axiom.daos.tourmate.platform.tour_management.domain.model.valueobjects.DepartureDateTime;
import axiom.daos.tourmate.platform.tour_management.domain.model.valueobjects.TourId;
import axiom.daos.tourmate.platform.tour_management.infrastructure.persistence.jpa.entities.TourSchedulePersistenceEntity;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@NullMarked
public interface TourSchedulePersistenceRepository extends JpaRepository<TourSchedulePersistenceEntity, Long> {

    @Override
    @EntityGraph(attributePaths = "participants")
    List<TourSchedulePersistenceEntity> findAll();

    @Override
    @EntityGraph(attributePaths = "participants")
    Optional<TourSchedulePersistenceEntity> findById(Long id);

    boolean existsByTourIdAndDepartureDateTime(TourId tourId, DepartureDateTime departureDateTime);

    void deleteAllByTourId(TourId tourId);
}
