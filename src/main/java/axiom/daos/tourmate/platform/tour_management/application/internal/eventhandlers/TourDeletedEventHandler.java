package axiom.daos.tourmate.platform.tour_management.application.internal.eventhandlers;

import axiom.daos.tourmate.platform.tour_management.application.commandservices.TourScheduleCommandService;
import axiom.daos.tourmate.platform.tour_management.domain.model.commands.DeleteAllTourSchedulesCommand;
import axiom.daos.tourmate.platform.tour_management.domain.model.events.TourDeletedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service("tourManagementTourDeletedEventHandler")
@Slf4j
public class TourDeletedEventHandler {

    private final TourScheduleCommandService tourScheduleCommandService;

    public TourDeletedEventHandler(TourScheduleCommandService tourScheduleCommandService) {
        this.tourScheduleCommandService = tourScheduleCommandService;
    }

    @EventListener(TourDeletedEvent.class)
    public void on(TourDeletedEvent event) {
        log.info("Tour {} deleted. Removing all associated tour schedules...", event.getTourId());
        var command = new DeleteAllTourSchedulesCommand(event.getTourId());
        tourScheduleCommandService.handle(command);
    }
}
