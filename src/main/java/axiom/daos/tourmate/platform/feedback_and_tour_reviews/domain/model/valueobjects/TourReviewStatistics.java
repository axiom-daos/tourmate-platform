package axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.valueobjects;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.aggregates.Review;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the rating statistics of a tour.
 */
public record TourReviewStatistics(
        Long tourId,
        int reviewCount,
        double averageRating,
        List<Integer> distribution
) {

    public TourReviewStatistics {
        distribution = List.copyOf(distribution);
    }

    /**
     * Calculates statistics from the reviews of a tour.
     */
    public static TourReviewStatistics fromReviews(
            Long tourId,
            List<Review> reviews
    ) {
        if (tourId == null || tourId <= 0) {
            throw new IllegalArgumentException("Invalid tour ID.");
        }

        var distribution = new ArrayList<Integer>(
                Collections.nCopies(6, 0)
        );

        long totalRating = 0;
        int reviewCount = 0;

        for (Review review : reviews) {
            if (!tourId.equals(review.getTourId())) {
                continue;
            }

            int rating = review.getRating();

            distribution.set(
                    rating,
                    distribution.get(rating) + 1
            );

            totalRating += rating;
            reviewCount++;
        }

        double averageRating = reviewCount == 0
                ? 0.0
                : (double) totalRating / reviewCount;

        return new TourReviewStatistics(
                tourId,
                reviewCount,
                averageRating,
                distribution
        );
    }
}