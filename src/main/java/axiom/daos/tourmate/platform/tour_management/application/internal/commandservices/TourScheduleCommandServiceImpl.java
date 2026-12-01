package axiom.daos.tourmate.platform.tour_management.application.internal.commandservices;

import axiom.daos.tourmate.platform.shared.application.result.ApplicationError;
import axiom.daos.tourmate.platform.shared.application.result.Result;
import axiom.daos.tourmate.platform.tour_management.application.commandservices.TourScheduleCommandService;
import axiom.daos.tourmate.platform.tour_management.application.internal.outboundservices.acl.ExternalIamService;
import axiom.daos.tourmate.platform.tour_management.domain.model.aggregates.TourSchedule;
import axiom.daos.tourmate.platform.tour_management.domain.model.commands.*;
import axiom.daos.tourmate.platform.tour_management.domain.model.events.TourScheduleCreatedEvent;
import axiom.daos.tourmate.platform.tour_management.domain.model.valueobjects.DepartureDateTime;
import axiom.daos.tourmate.platform.tour_management.domain.model.valueobjects.TourId;
import axiom.daos.tourmate.platform.tour_management.domain.model.valueobjects.UserId;
import axiom.daos.tourmate.platform.tour_management.domain.repositories.TourRepository;
import axiom.daos.tourmate.platform.tour_management.domain.repositories.TourScheduleRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.naming.spi.DirStateFactory;

@Service
public class TourScheduleCommandServiceImpl implements TourScheduleCommandService {

    private final TourScheduleRepository tourScheduleRepository;
    private final TourRepository tourRepository;
    private final ExternalIamService externalIamService;
    private final ApplicationEventPublisher eventPublisher;

    public TourScheduleCommandServiceImpl(TourScheduleRepository tourScheduleRepository, TourRepository tourRepository, ExternalIamService externalIamService, ApplicationEventPublisher eventPublisher) {
        this.tourScheduleRepository = tourScheduleRepository;
        this.tourRepository = tourRepository;
        this.externalIamService = externalIamService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Result<TourSchedule, ApplicationError> handle(CreateTourScheduleCommand command) {

        var result = this.tourRepository.findById(command.tourId().value());

        if(result.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Tour", command.tourId().value().toString()));
        }

        if(this.tourScheduleRepository.existsByTourIdAndDepartureDateTime(command.tourId(), command.departureDateTime())) {
            return Result.failure(ApplicationError.conflict(
                    "Tour-schedule",
                    "Tour Schedule with %s ID and departure datetime at %s already exists".formatted(command.tourId().value().toString(), command.departureDateTime().value().toString())));
        }

        var tourSchedule = new TourSchedule(command.tourId(), command.departureDateTime(), command.maxCapacity());

        try {
            tourSchedule = this.tourScheduleRepository.save(tourSchedule);
            this.eventPublisher.publishEvent(new TourScheduleCreatedEvent(this, command.tourId().value(), command.departureDateTime().value()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("create-tour-schedule", e.getMessage()));
        }

        return Result.success(tourSchedule);
    }

    @Override
    public Result<TourSchedule, ApplicationError> handle(UpdateTourSheduleCommand command) {

        var result = this.tourScheduleRepository.findById(command.id());

        if(result.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Tour-schedule", command.id().toString()));
        }

        var tourSchedule = result.get();

        try {
            tourSchedule.changeDepartureDateTimeAndMaxCapacity(new DepartureDateTime(command.departureDateTime()), command.maxCapacity());
            var tourScheduleSaved = this.tourScheduleRepository.save(tourSchedule);
            return Result.success(tourScheduleSaved);
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.conflict("Tour-Schedule", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("update-tour-schedule", e.getMessage()));
        }
    }

    @Override
    public Result<Long, ApplicationError> handle(DeleteTourScheduleCommand command) {

        if(!this.tourScheduleRepository.existsById(command.id())) {
            return Result.failure(ApplicationError.notFound("Tour-schedule", command.id().toString()));
        }

        try {
            this.tourScheduleRepository.deleteById(command.id());
            return Result.success(command.id());
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("delete-tour-schedule", e.getMessage()));
        }
    }

    @Override
    @Transactional
    public Result<Long, ApplicationError> handle(DeleteAllTourSchedulesCommand command) {
        tourScheduleRepository.deleteAllByTourId(new TourId(command.tourId()));
        return Result.success(command.tourId());
    }

    @Override
    public Result<TourSchedule, ApplicationError> handle(OpenTourScheduleCommand command) {

        var result = this.tourScheduleRepository.findById(command.id());

        if(result.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Tour-Schedule", command.id().toString()));
        }

        var tourSchedule = result.get();

        try {
            tourSchedule.open();
            var tourScheduleSaved = this.tourScheduleRepository.save(tourSchedule);
            return Result.success(tourScheduleSaved);
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.conflict("open-tour", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("open-tour", e.getMessage()));
        }


    }

    @Override
    public Result<TourSchedule, ApplicationError> handle(CloseTourScheduleCommand command) {
        var result = this.tourScheduleRepository.findById(command.id());

        if(result.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Tour-Schedule", command.id().toString()));
        }

        var tourSchedule = result.get();

        try {
            tourSchedule.close();
            var tourScheduleSaved = this.tourScheduleRepository.save(tourSchedule);
            return Result.success(tourScheduleSaved);
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.conflict("close-tour", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("close-tour", e.getMessage()));
        }
    }

    @Override
    public Result<TourSchedule, ApplicationError> handle(AddParticipantCommand command) {
        var result = this.tourScheduleRepository.findById(command.tourScheduleId());

        if(result.isEmpty()) {
            return Result.failure(ApplicationError.notFound("Tour-Schedule", command.tourScheduleId().toString()));
        }

        if(!this.externalIamService.userIsRegistered(new UserId(command.userId()))) {
            return Result.failure(ApplicationError.notFound("User", command.userId().toString()));
        }

        var tourSchedule = result.get();

        try {
            tourSchedule.addParticipant(new UserId(command.userId()));
            var tourScheduleSaved = this.tourScheduleRepository.save(tourSchedule);
            return Result.success(tourScheduleSaved);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.failure(ApplicationError.conflict("add-participant", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("add-participant", e.getMessage()));
        }
    }
}
