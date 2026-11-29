package axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.queries;

/**
 * Query to retrieve the rating statistics of a tour.
 */
public record GetTourReviewStatisticsQuery(Long tourId) {

    public GetTourReviewStatisticsQuery {

        if (tourId == null || tourId <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del tour debe ser mayor que cero."
            );
        }
    }
}