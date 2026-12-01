package axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.transform;

import axiom.daos.tourmate.platform.tourmonitoring.domain.model.aggregates.TourGuide;
import axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.resources.TourGuidesResource.TourGuideResource;

public final class TourGuideResourceFromEntityAssembler {

    private TourGuideResourceFromEntityAssembler() {
    }

    public static TourGuideResource toResourceFromEntity(TourGuide tourGuide) {
        return new TourGuideResource(
                tourGuide.getId(),
                tourGuide.getUserId(),
                tourGuide.getAgencyId(),
                tourGuide.getLanguages(),
                tourGuide.getPhoneNumber()
        );
    }
}
