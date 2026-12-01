package axiom.daos.tourmate.platform.tourmonitoring.application.queryservices;

import axiom.daos.tourmate.platform.tourmonitoring.domain.model.aggregates.TourGuide;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.queries.GetAllTourGuidesQuery;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.queries.GetTourGuideByIdQuery;

import java.util.List;
import java.util.Optional;

public interface TourGuideQueryService {
    Optional<TourGuide> handle(GetTourGuideByIdQuery query);
    List<TourGuide> handle(GetAllTourGuidesQuery query);
}
