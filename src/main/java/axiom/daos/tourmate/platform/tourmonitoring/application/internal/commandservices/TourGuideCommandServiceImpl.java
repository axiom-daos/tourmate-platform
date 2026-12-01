package axiom.daos.tourmate.platform.tourmonitoring.application.internal.commandservices;

import axiom.daos.tourmate.platform.shared.application.result.ApplicationError;
import axiom.daos.tourmate.platform.shared.application.result.Result;
import axiom.daos.tourmate.platform.tourmonitoring.application.commandservices.TourGuideCommandService;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.aggregates.TourGuide;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.CreateTourGuideCommand;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.DeleteTourGuideCommand;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.UpdateTourGuideCommand;
import axiom.daos.tourmate.platform.tourmonitoring.domain.repositories.TourGuideRepository;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class TourGuideCommandServiceImpl implements TourGuideCommandService {

    private final TourGuideRepository tourGuideRepository;

    public TourGuideCommandServiceImpl(TourGuideRepository tourGuideRepository) {
        this.tourGuideRepository = tourGuideRepository;
    }

    @Override
    public Result<TourGuide, ApplicationError> handle(CreateTourGuideCommand command) {
        if (command.userId() == null || command.agencyId() == null
                || command.languages() == null || command.languages().isEmpty()
                || command.phoneNumber() == null || command.phoneNumber().isBlank()) {
            return Result.failure(ApplicationError.validationError(
                    "TourGuide",
                    "userId, agencyId, languages and phoneNumber are required"
            ));
        }
        if (tourGuideRepository.existsByUserId(command.userId())) {
            return Result.failure(ApplicationError.conflict(
                    "TourGuide",
                    "A tour guide already exists for userId " + command.userId()
            ));
        }
        try {
            var tourGuide = TourGuide.reconstitute(
                    null,
                    command.userId(),
                    command.agencyId(),
                    command.languages(),
                    command.phoneNumber()
            );
            return Result.success(tourGuideRepository.save(tourGuide));
        } catch (Exception exception) {
            return Result.failure(ApplicationError.unexpected("create-tour-guide", exception.getMessage()));
        }
    }

    @Override
    public Result<TourGuide, ApplicationError> handle(UpdateTourGuideCommand command) {
        var existing = tourGuideRepository.findById(command.tourGuideId());
        if (existing.isEmpty()) {
            return Result.failure(ApplicationError.notFound("TourGuide", command.tourGuideId().toString()));
        }
        if (command.userId() == null || command.agencyId() == null
                || command.languages() == null || command.languages().isEmpty()
                || command.phoneNumber() == null || command.phoneNumber().isBlank()) {
            return Result.failure(ApplicationError.validationError(
                    "TourGuide",
                    "userId, agencyId, languages and phoneNumber are required"
            ));
        }
        boolean userIdAlreadyUsed = tourGuideRepository.findAll().stream()
                .anyMatch(tourGuide ->
                        !Objects.equals(tourGuide.getId(), command.tourGuideId())
                                && Objects.equals(tourGuide.getUserId(), command.userId()));
        if (userIdAlreadyUsed) {
            return Result.failure(ApplicationError.conflict(
                    "TourGuide",
                    "A tour guide already exists for userId " + command.userId()
            ));
        }
        try {
            var updated = existing.get().update(
                    command.userId(),
                    command.agencyId(),
                    command.languages(),
                    command.phoneNumber()
            );
            return Result.success(tourGuideRepository.save(updated));
        } catch (Exception exception) {
            return Result.failure(ApplicationError.unexpected("update-tour-guide", exception.getMessage()));
        }
    }

    @Override
    public Result<Long, ApplicationError> handle(DeleteTourGuideCommand command) {
        if (!tourGuideRepository.existsById(command.tourGuideId())) {
            return Result.failure(ApplicationError.notFound("TourGuide", command.tourGuideId().toString()));
        }
        try {
            tourGuideRepository.deleteById(command.tourGuideId());
            return Result.success(command.tourGuideId());
        } catch (Exception exception) {
            return Result.failure(ApplicationError.unexpected("delete-tour-guide", exception.getMessage()));
        }
    }
}
