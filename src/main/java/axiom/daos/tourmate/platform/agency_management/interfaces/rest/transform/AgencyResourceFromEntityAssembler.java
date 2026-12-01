package axiom.daos.tourmate.platform.agency_management.interfaces.rest.transform;

import axiom.daos.tourmate.platform.agency_management.domain.model.aggregates.Agency;
import axiom.daos.tourmate.platform.agency_management.interfaces.rest.resources.AgencyResource;

public final class AgencyResourceFromEntityAssembler {

    private AgencyResourceFromEntityAssembler() {
    }

    public static AgencyResource toResourceFromEntity(Agency agency) {
        return new AgencyResource(
                agency.getId(),
                agency.getOwnerId(),
                agency.getBusinessName(),
                agency.getDescription(),
                agency.getPhone(),
                agency.getContactEmail(),
                agency.getWebsite(),
                agency.getAddress()
        );
    }
}
