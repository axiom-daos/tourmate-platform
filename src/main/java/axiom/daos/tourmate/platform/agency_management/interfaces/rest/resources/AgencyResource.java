package axiom.daos.tourmate.platform.agency_management.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AgencyResource", description = "Tour agency information")
public record AgencyResource(
        Long id,
        Long ownerId,
        String businessName,
        String description,
        String phone,
        String contactEmail,
        String website,
        String address
) {
}
