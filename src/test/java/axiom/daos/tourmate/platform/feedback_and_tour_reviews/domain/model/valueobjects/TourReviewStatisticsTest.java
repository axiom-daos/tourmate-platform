package axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.valueobjects;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.aggregates.Review;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the calculation of tour review statistics.
 */
class TourReviewStatisticsTest {

    @Test
    void shouldCalculateAverageAndReviewCount() {
        var reviews = List.of(
                new Review(1L, 3L, 5),
                new Review(2L, 3L, 4),
                new Review(3L, 3L, 4)
        );

        var statistics = TourReviewStatistics.fromReviews(3L, reviews);

        assertEquals(Long.valueOf(3), statistics.tourId());
        assertEquals(3, statistics.reviewCount());
        assertEquals(13.0 / 3.0, statistics.averageRating(), 0.0001);
        assertEquals(List.of(0, 0, 0, 0, 2, 1), statistics.distribution());
    }

    @Test
    void shouldCalculateDistributionFromZeroToFive() {
        var reviews = List.of(
                new Review(1L, 3L, 0),
                new Review(2L, 3L, 1),
                new Review(3L, 3L, 2),
                new Review(4L, 3L, 3),
                new Review(5L, 3L, 4),
                new Review(6L, 3L, 5),
                new Review(7L, 3L, 5)
        );

        var statistics = TourReviewStatistics.fromReviews(3L, reviews);

        assertEquals(7, statistics.reviewCount());
        assertEquals(20.0 / 7.0, statistics.averageRating(), 0.0001);
        assertEquals(List.of(1, 1, 1, 1, 1, 2), statistics.distribution());
    }

    @Test
    void shouldIncludeZeroStarReviewsInAverage() {
        var reviews = List.of(
                new Review(1L, 3L, 0),
                new Review(2L, 3L, 5)
        );

        var statistics = TourReviewStatistics.fromReviews(3L, reviews);

        assertEquals(2, statistics.reviewCount());
        assertEquals(2.5, statistics.averageRating(), 0.0001);
        assertEquals(List.of(1, 0, 0, 0, 0, 1), statistics.distribution());
    }

    @Test
    void shouldIgnoreReviewsFromOtherTours() {
        var reviews = List.of(
                new Review(1L, 3L, 4),
                new Review(2L, 9L, 0),
                new Review(3L, 3L, 2),
                new Review(4L, 9L, 5)
        );

        var statistics = TourReviewStatistics.fromReviews(3L, reviews);

        assertEquals(2, statistics.reviewCount());
        assertEquals(3.0, statistics.averageRating(), 0.0001);
        assertEquals(List.of(0, 0, 1, 0, 1, 0), statistics.distribution());
    }

    @Test
    void shouldReturnZeroStatisticsWhenThereAreNoReviews() {
        var statistics = TourReviewStatistics.fromReviews(3L, List.of());

        assertEquals(Long.valueOf(3), statistics.tourId());
        assertEquals(0, statistics.reviewCount());
        assertEquals(0.0, statistics.averageRating(), 0.0001);
        assertEquals(List.of(0, 0, 0, 0, 0, 0), statistics.distribution());
    }

    @Test
    void shouldReturnZeroStatisticsWhenNoReviewsMatchTour() {
        var reviews = List.of(new Review(1L, 9L, 5));

        var statistics = TourReviewStatistics.fromReviews(3L, reviews);

        assertEquals(0, statistics.reviewCount());
        assertEquals(0.0, statistics.averageRating(), 0.0001);
        assertEquals(List.of(0, 0, 0, 0, 0, 0), statistics.distribution());
    }

    @Test
    void shouldRejectInvalidTourIdentifiers() {
        assertThrows(IllegalArgumentException.class,
                () -> TourReviewStatistics.fromReviews(null, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> TourReviewStatistics.fromReviews(0L, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> TourReviewStatistics.fromReviews(-1L, List.of()));
    }

    @Test
    void shouldKeepDistributionImmutable() {
        var distribution = new ArrayList<>(List.of(0, 0, 0, 0, 0, 1));
        var statistics = new TourReviewStatistics(3L, 1, 5.0, distribution);

        distribution.set(5, 0);

        assertEquals(List.of(0, 0, 0, 0, 0, 1), statistics.distribution());
        assertThrows(UnsupportedOperationException.class,
                () -> statistics.distribution().set(5, 2));
    }
}
