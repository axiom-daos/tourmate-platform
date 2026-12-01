package axiom.daos.tourmate.platform.agency_management.application.internal.queryservices;

import axiom.daos.tourmate.platform.agency_management.application.queryservices.AgencyQueryService;
import axiom.daos.tourmate.platform.agency_management.domain.model.aggregates.Agency;
import axiom.daos.tourmate.platform.agency_management.domain.model.queries.GetAllAgenciesQuery;
import axiom.daos.tourmate.platform.agency_management.domain.repositories.AgencyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AgencyQueryServiceImpl implements AgencyQueryService {

    private final AgencyRepository agencyRepository;

    public AgencyQueryServiceImpl(AgencyRepository agencyRepository) {
        this.agencyRepository = agencyRepository;
    }

    @Override
    public List<Agency> handle(GetAllAgenciesQuery query) {
        return agencyRepository.findAll();
    }
}
