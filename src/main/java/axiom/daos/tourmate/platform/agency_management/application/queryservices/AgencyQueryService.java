package axiom.daos.tourmate.platform.agency_management.application.queryservices;

import axiom.daos.tourmate.platform.agency_management.domain.model.aggregates.Agency;
import axiom.daos.tourmate.platform.agency_management.domain.model.queries.GetAllAgenciesQuery;

import java.util.List;

public interface AgencyQueryService {
    List<Agency> handle(GetAllAgenciesQuery query);
}
