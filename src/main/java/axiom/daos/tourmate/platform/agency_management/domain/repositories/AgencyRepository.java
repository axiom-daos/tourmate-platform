package axiom.daos.tourmate.platform.agency_management.domain.repositories;

import axiom.daos.tourmate.platform.agency_management.domain.model.aggregates.Agency;

import java.util.List;

public interface AgencyRepository {
    List<Agency> findAll();
}
