package axiom.daos.tourmate.platform.tour_management.domain.model.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class TourDeletedEvent extends ApplicationEvent {
    private final Long tourId;


    public TourDeletedEvent(Object source, Long tourId) {
        super(source);
        this.tourId = tourId;
    }
}
