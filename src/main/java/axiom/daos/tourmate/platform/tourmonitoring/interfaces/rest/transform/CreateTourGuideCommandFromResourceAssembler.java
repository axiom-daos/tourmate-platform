package axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.transform;

import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.CreateTourGuideCommand;
import axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.resources.CreateTourGuideResource;

public final class CreateTourGuideCommandFromResourceAssembler {
    private CreateTourGuideCommandFromResourceAssembler() {
    }

    public static CreateTourGuideCommand toCommandFromResource(CreateTourGuideResource resource) {
        return new CreateTourGuideCommand(
                resource.userId(),
                resource.agencyId(),
                resource.languages(),
                resource.phoneNumber()
        );
    }
}
