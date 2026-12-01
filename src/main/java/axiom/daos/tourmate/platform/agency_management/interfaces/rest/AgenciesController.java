package axiom.daos.tourmate.platform.agency_management.interfaces.rest;

import axiom.daos.tourmate.platform.agency_management.application.queryservices.AgencyQueryService;
import axiom.daos.tourmate.platform.agency_management.domain.model.queries.GetAllAgenciesQuery;
import axiom.daos.tourmate.platform.agency_management.interfaces.rest.resources.AgenciesResource;
import axiom.daos.tourmate.platform.agency_management.interfaces.rest.resources.AgencyResource;
import axiom.daos.tourmate.platform.agency_management.interfaces.rest.transform.AgencyResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping(value = "/api/v1/agencies", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Agencies", description = "Tour agency endpoints")
public class AgenciesController {

    private final AgencyQueryService agencyQueryService;

    public AgenciesController(AgencyQueryService agencyQueryService) {
        this.agencyQueryService = agencyQueryService;
    }

    @GetMapping
    @Operation(summary = "Get all agencies", description = "Retrieves the registered tour agencies.")
    @ApiResponse(
            responseCode = "200",
            description = "Agencies retrieved successfully",
            content = @Content(schema = @Schema(implementation = AgenciesResource.class))
    )
    public ResponseEntity<AgenciesResource> getAllAgencies() {
        List<AgencyResource> agencies = agencyQueryService.handle(new GetAllAgenciesQuery())
                .stream()
                .map(AgencyResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(new AgenciesResource(agencies));
    }
}
