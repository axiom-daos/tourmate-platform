package axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.transform;

import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.UpdateTourGuideCommand;
import axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.resources.UpdateTourGuideResource;

public final class UpdateTourGuideCommandFromResourceAssembler {
    private UpdateTourGuideCommandFromResourceAssembler() {
    }

    public static UpdateTourGuideCommand toCommandFromResource(
            Long tourGuideId,
            UpdateTourGuideResource resource
    ) {
        return new UpdateTourGuideCommand(
                tourGuideId,
                resource.userId(),
                resource.agencyId(),
                resource.languages(),
                resource.phoneNumber()
        );
    }
}
