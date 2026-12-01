package axiom.daos.tourmate.platform.tour_management.application.internal.eventhandlers;

import axiom.daos.tourmate.platform.tour_management.domain.model.events.TourScheduleCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service("tourManagementTourScheduleCreatedEventHandler")
@Slf4j
public class TourScheduleCreatedEventHandler {

    @EventListener(TourScheduleCreatedEvent.class)
    public void on(TourScheduleCreatedEvent event) {
        log.info("Tour schedule created for agency {} with departure date and time {}", event.getTourId(), event.getDepartureDateTime());
    }
}
