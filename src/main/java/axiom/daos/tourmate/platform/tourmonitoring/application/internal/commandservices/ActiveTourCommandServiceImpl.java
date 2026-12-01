package axiom.daos.tourmate.platform.tourmonitoring.application.internal.commandservices;

import axiom.daos.tourmate.platform.shared.application.result.ApplicationError;
import axiom.daos.tourmate.platform.shared.application.result.Result;
import axiom.daos.tourmate.platform.tourmonitoring.application.commandservices.ActiveTourCommandService;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.aggregates.ActiveTour;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.CreateActiveTourCommand;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.DeleteActiveTourCommand;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.UpdateActiveTourCommand;
import axiom.daos.tourmate.platform.tourmonitoring.domain.repositories.ActiveTourRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Objects;

@Service
public class ActiveTourCommandServiceImpl implements ActiveTourCommandService {
    private final ActiveTourRepository activeTourRepository;

    public ActiveTourCommandServiceImpl(ActiveTourRepository activeTourRepository) {
        this.activeTourRepository = activeTourRepository;
    }

    @Override
    public Result<Long, ApplicationError> handle(CreateActiveTourCommand command) {
        if (hasGuideTourOnSameDay(command.tourGuideId(), command.startedAt(), null)) {
            return Result.failure(ApplicationError.businessRuleViolation(
                    "GUIDE_SAME_DAY_CONFLICT",
                    "No se puede asignar más de 1 tour al mismo guía en el mismo día."
            ));
        }

        var activeTour = new ActiveTour(command);
        try {
            activeTour = activeTourRepository.save(activeTour);
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("create-active-tour", e.getMessage()));
        }
        return Result.success(activeTour.getId());
    }

    @Override
    public Result<ActiveTour, ApplicationError> handle(UpdateActiveTourCommand command) {

        var result = activeTourRepository.findById(command.activeTourId());
        if (result.isEmpty())
            return Result.failure(ApplicationError.notFound("ActiveTour", command.activeTourId().toString()));
        if (hasGuideTourOnSameDay(command.tourGuideId(), command.startedAt(), command.activeTourId())) {
            return Result.failure(ApplicationError.businessRuleViolation(
                    "GUIDE_SAME_DAY_CONFLICT",
                    "No se puede asignar más de 1 tour al mismo guía en el mismo día."
            ));
        }
        var activeTourToUpdate = result.get();
        try {
            var updatedActiveTour = activeTourRepository.save(activeTourToUpdate.updateInformation
                    (command.tourScheduleId(),
                            command.tourGuideId(),
                            command.currentLatitude(),
                            command.currentLongitude(),
                            command.startedAt(),
                            command.finishedAt(),
                            command.status()));
            return Result.success(updatedActiveTour);
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("update-active-tour", e.getMessage()));
        }
    }

    private boolean hasGuideTourOnSameDay(Long guideId, String startedAt, Long excludeActiveTourId) {
        LocalDate targetDate = extractLocalDate(startedAt);
        if (guideId == null || targetDate == null) {
            return false;
        }
        return activeTourRepository.findByTourGuideId(guideId).stream()
                .filter(existing -> excludeActiveTourId == null || !Objects.equals(existing.getId(), excludeActiveTourId))
                .map(existing -> extractLocalDate(existing.getStartedAt()))
                .anyMatch(targetDate::equals);
    }

    private static LocalDate extractLocalDate(String rawStartedAt) {
        if (rawStartedAt == null || rawStartedAt.isBlank()) {
            return null;
        }
        String trimmed = rawStartedAt.trim();
        try {
            return Instant.parse(trimmed).atZone(ZoneId.systemDefault()).toLocalDate();
        } catch (Exception ignored) {
        }
        try {
            return OffsetDateTime.parse(trimmed).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate();
        } catch (Exception ignored) {
        }
        try {
            return LocalDateTime.parse(trimmed).toLocalDate();
        } catch (Exception ignored) {
        }
        try {
            return LocalDate.parse(trimmed.length() >= 10 ? trimmed.substring(0, 10) : trimmed);
        } catch (Exception ignored) {
            return null;
        }
    }

    @Override
    public Result<Long, ApplicationError> handle(DeleteActiveTourCommand command) {
        if (!activeTourRepository.existsById(command.activeTourId())) {
            return Result.failure(ApplicationError.notFound("ActiveTour", command.activeTourId().toString()));
        }
        try {
            activeTourRepository.deleteById(command.activeTourId());
            return Result.success(command.activeTourId());
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("delete-activeTour", e.getMessage()));
        }
    }


}
