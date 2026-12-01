package axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.transform;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.valueobjects.TourReviewStatistics;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.resources.TourReviewStatisticsResource;

/**
 * Converts tour review statistics into a REST resource.
 */
public class TourReviewStatisticsResourceFromEntityAssembler {

    public static TourReviewStatisticsResource toResourceFromEntity(
            TourReviewStatistics entity
    ) {
        return new TourReviewStatisticsResource(
                entity.tourId(),
                entity.reviewCount(),
                entity.averageRating(),
                entity.distribution()
        );
    }
}