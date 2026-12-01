package axiom.daos.tourmate.platform.tourmonitoring.domain.repositories;

import axiom.daos.tourmate.platform.tourmonitoring.domain.model.aggregates.TourGuide;

import java.util.List;
import java.util.Optional;

public interface TourGuideRepository {
    Optional<TourGuide> findById(Long id);
    List<TourGuide> findAll();
    boolean existsById(Long id);
    boolean existsByUserId(Long userId);
    TourGuide save(TourGuide tourGuide);
    void deleteById(Long id);
}
