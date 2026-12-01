package axiom.daos.tourmate.platform.tourmonitoring.application.commandservices;

import axiom.daos.tourmate.platform.shared.application.result.ApplicationError;
import axiom.daos.tourmate.platform.shared.application.result.Result;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.aggregates.TourGuide;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.CreateTourGuideCommand;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.DeleteTourGuideCommand;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.UpdateTourGuideCommand;

public interface TourGuideCommandService {
    Result<TourGuide, ApplicationError> handle(CreateTourGuideCommand command);
    Result<TourGuide, ApplicationError> handle(UpdateTourGuideCommand command);
    Result<Long, ApplicationError> handle(DeleteTourGuideCommand command);
}
