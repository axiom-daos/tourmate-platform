package axiom.daos.tourmate.platform.feedback_and_tour_reviews.infrastructure.acl;

import axiom.daos.tourmate.platform.tourmonitoring.domain.model.valueobjects.ParticipantAttendanceStatus;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.valueobjects.TourStatus;
import axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.entities.TourExecutionPersistenceEntity;
import axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.entities.TourExecutionPersistenceEntity.ParticipantStatusEmbeddable;
import axiom.daos.tourmate.platform.tourmonitoring.infrastructure.persistence.jpa.repositories.TourExecutionPersistenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for tourist eligibility to publish tour reviews.
 */
@ExtendWith(MockitoExtension.class)
class ReviewEligibilityServiceImplTest {

    private static final Long USER_ID = 1L;
    private static final Long TOUR_ID = 3L;

    @Mock
    private TourExecutionPersistenceRepository tourExecutionRepository;

    private ReviewEligibilityServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ReviewEligibilityServiceImpl(tourExecutionRepository);
    }

    private ParticipantStatusEmbeddable participant(
            Long participantId, Long touristId, ParticipantAttendanceStatus status) {
        var participant = new ParticipantStatusEmbeddable();
        participant.setParticipantId(participantId);
        participant.setTouristId(touristId);
        participant.setStatus(status);
        return participant;
    }

    private TourExecutionPersistenceEntity execution(
            Long tourId, TourStatus status, ParticipantStatusEmbeddable... participants) {
        var execution = new TourExecutionPersistenceEntity();
        execution.setTourId(tourId);
        execution.setStatus(status);
        execution.setParticipants(List.of(participants));
        return execution;
    }

    private void givenExecutions(TourExecutionPersistenceEntity... executions) {
        when(tourExecutionRepository.findByParticipantTouristId(USER_ID))
                .thenReturn(List.of(executions));
    }

    private ParticipantStatusEmbeddable presentTourist() {
        return participant(10L, USER_ID, ParticipantAttendanceStatus.PRESENT);
    }

    @Test
    void shouldAllowPresentTouristInCompletedTour() {
        givenExecutions(execution(TOUR_ID, TourStatus.COMPLETED, presentTourist()));

        assertTrue(service.canReview(USER_ID, TOUR_ID));
        verify(tourExecutionRepository).findByParticipantTouristId(USER_ID);
    }

    @Test
    void shouldRejectWhenTouristHasNoExecutions() {
        givenExecutions();

        assertFalse(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldRejectDifferentTour() {
        givenExecutions(execution(4L, TourStatus.COMPLETED, presentTourist()));

        assertFalse(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldRejectScheduledTour() {
        givenExecutions(execution(TOUR_ID, TourStatus.SCHEDULED, presentTourist()));

        assertFalse(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldRejectTourInProgress() {
        givenExecutions(execution(TOUR_ID, TourStatus.IN_PROGRESS, presentTourist()));

        assertFalse(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldRejectPausedTour() {
        givenExecutions(execution(TOUR_ID, TourStatus.PAUSED, presentTourist()));

        assertFalse(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldRejectAbortedTour() {
        givenExecutions(execution(TOUR_ID, TourStatus.ABORTED, presentTourist()));

        assertFalse(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldRejectAbsentTourist() {
        givenExecutions(execution(TOUR_ID, TourStatus.COMPLETED,
                participant(10L, USER_ID, ParticipantAttendanceStatus.ABSENT)));

        assertFalse(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldRejectPendingAttendance() {
        givenExecutions(execution(TOUR_ID, TourStatus.COMPLETED,
                participant(10L, USER_ID, ParticipantAttendanceStatus.PENDING)));

        assertFalse(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldRejectParticipantIdCollision() {
        // A matching participantId is not proof of the tourist's identity.
        givenExecutions(execution(TOUR_ID, TourStatus.COMPLETED,
                participant(USER_ID, 99L, ParticipantAttendanceStatus.PRESENT)));

        assertFalse(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldRejectWhenOnlyAnotherTouristIsPresent() {
        givenExecutions(execution(TOUR_ID, TourStatus.COMPLETED,
                participant(10L, USER_ID, ParticipantAttendanceStatus.ABSENT),
                participant(11L, 99L, ParticipantAttendanceStatus.PRESENT)));

        assertFalse(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldAllowPreviousCompletedExecution() {
        givenExecutions(
                execution(TOUR_ID, TourStatus.IN_PROGRESS, presentTourist()),
                execution(TOUR_ID, TourStatus.COMPLETED, presentTourist()));

        assertTrue(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldRequireCompletionAndAttendanceInSameExecution() {
        givenExecutions(
                execution(TOUR_ID, TourStatus.IN_PROGRESS, presentTourist()),
                execution(TOUR_ID, TourStatus.COMPLETED,
                        participant(10L, USER_ID, ParticipantAttendanceStatus.ABSENT)));

        assertFalse(service.canReview(USER_ID, TOUR_ID));
    }

    @Test
    void shouldRejectInvalidIdentifiersWithoutQueryingRepository() {
        assertFalse(service.canReview(null, TOUR_ID));
        assertFalse(service.canReview(0L, TOUR_ID));
        assertFalse(service.canReview(-1L, TOUR_ID));
        assertFalse(service.canReview(USER_ID, null));
        assertFalse(service.canReview(USER_ID, 0L));
        assertFalse(service.canReview(USER_ID, -1L));

        verifyNoInteractions(tourExecutionRepository);
    }

    @Test
    void shouldPropagateRepositoryFailure() {
        var failure = new IllegalStateException("Repository unavailable");
        when(tourExecutionRepository.findByParticipantTouristId(USER_ID))
                .thenThrow(failure);

        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> service.canReview(USER_ID, TOUR_ID)));
    }
}
