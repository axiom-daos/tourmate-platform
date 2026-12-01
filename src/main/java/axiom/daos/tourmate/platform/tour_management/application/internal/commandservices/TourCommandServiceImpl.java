package axiom.daos.tourmate.platform.tour_management.application.internal.commandservices;

import axiom.daos.tourmate.platform.shared.application.result.ApplicationError;
import axiom.daos.tourmate.platform.shared.application.result.Result;
import axiom.daos.tourmate.platform.tour_management.application.commandservices.TourCommandService;
import axiom.daos.tourmate.platform.tour_management.domain.model.aggregates.Tour;
import axiom.daos.tourmate.platform.tour_management.domain.model.commands.*;
import axiom.daos.tourmate.platform.tour_management.domain.model.entities.Checkpoint;
import axiom.daos.tourmate.platform.tour_management.domain.model.events.TourCreatedEvent;
import axiom.daos.tourmate.platform.tour_management.domain.model.events.TourDeletedEvent;
import axiom.daos.tourmate.platform.tour_management.domain.model.valueobjects.CheckpointId;
import axiom.daos.tourmate.platform.tour_management.domain.repositories.TourRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TourCommandServiceImpl implements TourCommandService {

    private final TourRepository tourRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TourCommandServiceImpl(TourRepository tourRepository, ApplicationEventPublisher eventPublisher) {
        this.tourRepository = tourRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Result<Tour, ApplicationError> handle(CreateTourCommand command) {

        if(this.tourRepository.existsByTitle(command.tourDetails().title())) {
            return Result.failure(ApplicationError.conflict("Tour", "Title %s already exists".formatted(command.tourDetails().title())));
        }

        var tour = new Tour(command.agencyId(), command.tourDetails());

        try {
            tour = this.tourRepository.save(tour);
            this.eventPublisher.publishEvent(new TourCreatedEvent(this, command.agencyId().value(), command.tourDetails().title()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("create-tour", e.getMessage()));
        }

        return Result.success(tour);
    }

    @Override
    public Result<Tour, ApplicationError> handle(UpdateTourCommand command) {

        var result = this.tourRepository.findById(command.tourId());

        if(result.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Tour", command.tourId().toString()));
        }

        var tourToUpdate = result.get();

        try {
            var tourUpdated = this.tourRepository.save(tourToUpdate.changeDetails(command.tourDetails()));

            return Result.success(tourUpdated);
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("update-tour", e.getMessage()));
        }
    }


    @Override
    @Transactional
    public Result<Long, ApplicationError> handle(DeleteTourCommand command) {
        if(!this.tourRepository.existsById(command.id())) {
            return Result.failure(ApplicationError.notFound("Tour", command.id().toString()));
        }

        try {
            this.tourRepository.deleteById(command.id());

            this.eventPublisher.publishEvent(new TourDeletedEvent(this, command.id()));
            return Result.success(command.id());
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("delete-tour", e.getMessage()));
        }
    }

    @Override
    public Result<Tour, ApplicationError> handle(AddCheckpointToTourCommand command) {

        var result = this.tourRepository.findById(command.tourId());

        if(result.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Tour", command.tourId().toString()));
        }

        var tour = result.get();

        var newCheckpoint = new Checkpoint(
                command.name(),
                command.location(),
                command.order(),
                command.description());

        tour.addCheckpoint(newCheckpoint);

        try {
            var tourSaved = this.tourRepository.save(tour);
            return Result.success(tourSaved);

        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("add-checkpoint", e.getMessage()));
        }

    }

    @Override
    public Result<Long, ApplicationError> handle(DeleteCheckpointCommand command) {

        var result = this.tourRepository.findById(command.tourId());

        if(result.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Tour", command.tourId().toString()));
        }

        var tour = result.get();

        try {
            tour.removeCheckpoint(new CheckpointId(command.checkpointId()));
            this.tourRepository.save(tour);
            return Result.success(command.checkpointId());
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("delete-checkpoint", e.getMessage()));
        }
    }

    @Override
    public Result<Tour, ApplicationError> handle(PublishTourCommand command) {
        var result = this.tourRepository.findById(command.id());

        if(result.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Tour", command.id().toString()));
        }

        var tour = result.get();

        try {
            tour.publish();
            var tourSaved = this.tourRepository.save(tour);
            return Result.success(tourSaved);
        } catch (IllegalStateException e) {
            return Result.failure(ApplicationError.conflict("publish-tour", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("publish-tour", e.getMessage()));
        }
    }

    @Override
    public Result<Tour, ApplicationError> handle(MakeTourUnavailableCommand command) {
        var result = this.tourRepository.findById(command.id());

        if(result.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Tour", command.id().toString()));
        }

        var tour = result.get();

        try {
            tour.makeUnavailable();
            var tourSaved = this.tourRepository.save(tour);
            return Result.success(tourSaved);
        } catch (IllegalStateException e) {
            return Result.failure(ApplicationError.conflict("make-unavailable-tour", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("make-unavailable-tour", e.getMessage()));
        }

    }
}
