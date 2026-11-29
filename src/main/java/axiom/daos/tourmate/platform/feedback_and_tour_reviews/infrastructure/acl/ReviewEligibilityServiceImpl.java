package axiom.daos.tourmate.platform.feedback_and_tour_reviews.infrastructure.acl;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.application.acl.ReviewEligibilityService;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.valueobjects.ParticipantAttendanceStatus;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.valueobjects.TourStatus;
import axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.repositories.TourExecutionPersistenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adapts tour monitoring data to the review eligibility contract.
 */
@Service
@Transactional(readOnly = true)
public class ReviewEligibilityServiceImpl implements ReviewEligibilityService {

    private final TourExecutionPersistenceRepository tourExecutionRepository;

    public ReviewEligibilityServiceImpl(
            TourExecutionPersistenceRepository tourExecutionRepository
    ) {
        this.tourExecutionRepository = tourExecutionRepository;
    }

    @Override
    public boolean canReview(Long userId, Long tourId) {
        if (userId == null || userId <= 0 || tourId == null || tourId <= 0) {
            return false;
        }

        return tourExecutionRepository.findByParticipantTouristId(userId)
                .stream()
                .filter(execution -> tourId.equals(execution.getTourId()))
                .filter(execution -> execution.getStatus() == TourStatus.COMPLETED)
                .anyMatch(execution -> execution.getParticipants().stream()
                        .anyMatch(participant -> userId.equals(participant.getTouristId())
                                && participant.getStatus() == ParticipantAttendanceStatus.PRESENT));
    }
}
