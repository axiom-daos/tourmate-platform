package axiom.daos.tourmate.platform.tour_management.domain.model.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

@Getter
public class TourScheduleCreatedEvent extends ApplicationEvent {

    private final Long tourId;
    private final LocalDateTime departureDateTime;

    public TourScheduleCreatedEvent(Object source, Long tourId, LocalDateTime departureDateTime) {
        super(source);

        this.tourId = tourId;
        this.departureDateTime = departureDateTime;
    }
}
