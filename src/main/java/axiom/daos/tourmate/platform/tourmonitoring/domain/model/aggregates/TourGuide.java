package axiom.daos.tourmate.platform.tourmonitoring.domain.model.aggregates;

import axiom.daos.tourmate.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.util.List;

@Getter
public class TourGuide extends AbstractDomainAggregateRoot<TourGuide> {

    private final Long id;
    private final Long userId;
    private final Long agencyId;
    private final List<String> languages;
    private final String phoneNumber;

    private TourGuide(
            Long id,
            Long userId,
            Long agencyId,
            List<String> languages,
            String phoneNumber
    ) {
        this.id = id;
        this.userId = userId;
        this.agencyId = agencyId;
        this.languages = List.copyOf(languages);
        this.phoneNumber = phoneNumber;
    }

    public static TourGuide reconstitute(
            Long id,
            Long userId,
            Long agencyId,
            List<String> languages,
            String phoneNumber
    ) {
        return new TourGuide(id, userId, agencyId, languages, phoneNumber);
    }

    public TourGuide update(Long userId, Long agencyId, List<String> languages, String phoneNumber) {
        return new TourGuide(this.id, userId, agencyId, languages, phoneNumber);
    }
}
