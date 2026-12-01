package axiom.daos.tourmate.platform.tourmonitoring.application.internal.queryservices;

import axiom.daos.tourmate.platform.tourmonitoring.application.queryservices.TourGuideQueryService;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.aggregates.TourGuide;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.queries.GetAllTourGuidesQuery;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.queries.GetTourGuideByIdQuery;
import axiom.daos.tourmate.platform.tourmonitoring.domain.repositories.TourGuideRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TourGuideQueryServiceImpl implements TourGuideQueryService {

    private final TourGuideRepository tourGuideRepository;

    public TourGuideQueryServiceImpl(TourGuideRepository tourGuideRepository) {
        this.tourGuideRepository = tourGuideRepository;
    }

    @Override
    public List<TourGuide> handle(GetAllTourGuidesQuery query) {
        return tourGuideRepository.findAll();
    }

    @Override
    public Optional<TourGuide> handle(GetTourGuideByIdQuery query) {
        return tourGuideRepository.findById(query.tourGuideId());
    }
}
