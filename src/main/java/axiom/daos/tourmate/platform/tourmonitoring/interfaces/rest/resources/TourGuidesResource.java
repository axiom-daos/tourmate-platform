package axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record TourGuidesResource(
        @JsonProperty("tour_guides") List<TourGuideResource> tourGuides
) {
    public record TourGuideResource(
            Long id,
            Long userId,
            Long agencyId,
            List<String> languages,
            String phoneNumber
    ) {
    }
}
