package axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.resources;

import java.util.List;

/**
 * Represents the rating statistics of a tour
 * in the REST API response.
 */
public record TourReviewStatisticsResource(
        Long tourId,
        int reviewCount,
        double averageRating,
        List<Integer> distribution
) {
}