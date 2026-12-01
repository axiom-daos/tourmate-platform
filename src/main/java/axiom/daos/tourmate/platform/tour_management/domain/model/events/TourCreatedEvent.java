package axiom.daos.tourmate.platform.tour_management.domain.model.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class TourCreatedEvent extends ApplicationEvent {

    private final Long agencyId;

    private final String title;


    public TourCreatedEvent(Object source, Long agencyId, String title) {
        super(source);
        this.agencyId = agencyId;
        this.title = title;
    }
}
