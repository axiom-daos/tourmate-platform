package axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.adapters;

import axiom.daos.tourmate.platform.tourmonitoring.domain.model.aggregates.TourGuide;
import axiom.daos.tourmate.platform.tourmonitoring.domain.repositories.TourGuideRepository;
import axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.assemblers.TourGuidePersistenceAssembler;
import axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.repositories.TourGuidePersistenceRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TourGuideRepositoryImpl implements TourGuideRepository {

    private final TourGuidePersistenceRepository persistenceRepository;

    public TourGuideRepositoryImpl(TourGuidePersistenceRepository persistenceRepository) {
        this.persistenceRepository = persistenceRepository;
    }

    @Override
    public Optional<TourGuide> findById(Long id) {
        return persistenceRepository.findById(id)
                .map(TourGuidePersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<TourGuide> findAll() {
        return persistenceRepository.findAll().stream()
                .map(TourGuidePersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public boolean existsById(Long id) {
        return persistenceRepository.existsById(id);
    }

    @Override
    public boolean existsByUserId(Long userId) {
        return persistenceRepository.existsByUserId(userId);
    }

    @Override
    public TourGuide save(TourGuide tourGuide) {
        var saved = persistenceRepository.save(
                TourGuidePersistenceAssembler.toPersistenceFromDomain(tourGuide)
        );
        return TourGuidePersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public void deleteById(Long id) {
        persistenceRepository.deleteById(id);
    }
}
