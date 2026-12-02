package axiom.daos.tourmate.platform.tour_management.infrastructure.persistence.jpa.repositories;

import axiom.daos.tourmate.platform.tour_management.infrastructure.persistence.jpa.entities.TourPersistenceEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TourPersistenceRepository extends JpaRepository<TourPersistenceEntity, Long> {

    @Override
    @EntityGraph(attributePaths = "checkpoints")
    List<TourPersistenceEntity> findAll();


    @EntityGraph(attributePaths = "checkpoints")
    Optional<TourPersistenceEntity> findById(Long id);

    boolean existsByTourDetailsTitle(String title);
}