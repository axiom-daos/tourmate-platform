package axiom.daos.tourmate.platform.feedback_and_tour_reviews.application.acl;

/**
 * Contract for validating tourist eligibility
 * to publish a tour review.
 */
public interface ReviewEligibilityService {

    boolean canReview(Long userId, Long tourId);

}