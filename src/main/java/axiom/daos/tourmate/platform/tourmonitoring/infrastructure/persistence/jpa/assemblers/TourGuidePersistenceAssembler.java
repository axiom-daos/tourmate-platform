package axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.assemblers;

import axiom.daos.tourmate.platform.tourmonitoring.domain.model.aggregates.TourGuide;
import axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.entities.TourGuidePersistenceEntity;

import java.util.ArrayList;

public final class TourGuidePersistenceAssembler {

    private TourGuidePersistenceAssembler() {
    }

    public static TourGuide toDomainFromPersistence(TourGuidePersistenceEntity entity) {
        if (entity == null) return null;
        return TourGuide.reconstitute(
                entity.getId(),
                entity.getUserId(),
                entity.getAgencyId(),
                entity.getLanguages(),
                entity.getPhoneNumber()
        );
    }

    public static TourGuidePersistenceEntity toPersistenceFromDomain(TourGuide tourGuide) {
        if (tourGuide == null) return null;
        var entity = new TourGuidePersistenceEntity();
        if (tourGuide.getId() != null) entity.setId(tourGuide.getId());
        entity.setUserId(tourGuide.getUserId());
        entity.setAgencyId(tourGuide.getAgencyId());
        entity.setLanguages(new ArrayList<>(tourGuide.getLanguages()));
        entity.setPhoneNumber(tourGuide.getPhoneNumber());
        return entity;
    }
}
