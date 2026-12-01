package axiom.daos.tourmate.platform.tour_management.application.internal.eventhandlers;

import axiom.daos.tourmate.platform.tour_management.domain.model.events.TourCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service("tourManagementTourCreatedEventHandler")
@Slf4j
public class TourCreatedEventHandler {

    @EventListener(TourCreatedEvent.class)
    public void on(TourCreatedEvent event) {
        log.info("Tour with title '{}' created for agency {}", event.getTitle(), event.getAgencyId());
    }
}
