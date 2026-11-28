package axiom.daos.tourmate.platform.safety_and_incident_management.interfaces.rest;

import axiom.daos.tourmate.platform.safety_and_incident_management.application.internal.commandservices.IncidentCommandService;
import axiom.daos.tourmate.platform.safety_and_incident_management.application.internal.queryservices.IncidentQueryService;
import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.IncidentSeverity;
import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.IncidentStatus;
import axiom.daos.tourmate.platform.safety_and_incident_management.interfaces.rest.resources.CreateIncidentResource;
import axiom.daos.tourmate.platform.safety_and_incident_management.interfaces.rest.resources.IncidentResource;
import axiom.daos.tourmate.platform.safety_and_incident_management.interfaces.rest.resources.UpdateIncidentResource;
import axiom.daos.tourmate.platform.safety_and_incident_management.interfaces.rest.transform.IncidentResourceAssembler;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.jspecify.annotations.NullMarked;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@NullMarked
@RestController
@RequestMapping("/api/v1/incidents")
@Tag(name = "Incidents", description = "Available Incident Management CRUD Endpoints")
public class IncidentsController {

    private final IncidentCommandService incidentCommandService;
    private final IncidentQueryService incidentQueryService;

        this.incidentCommandService = incidentCommandService;
        this.incidentQueryService = incidentQueryService;
    }

    @GetMapping
    public ResponseEntity<List<IncidentResource>> getAllIncidents() {
        var incidents = incidentQueryService.getAllIncidents();
        var resources = incidents.stream()
                .map(IncidentResourceAssembler::toResourceFromEntity)
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidentResource> getIncidentById(@PathVariable Long id) {
        return incidentQueryService.getIncidentById(id)
                .map(IncidentResourceAssembler::toResourceFromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
                resource.activeTourId(),
                resource.reportedByUserId(),
                resource.description(),
                resource.latitude(),
                resource.longitude(),
                resource.reportedAt(),
                resource.resolutionNote(),
                resource.reporterRole()
        );
    }

    @PutMapping("/{id}")
                id,
                resource.activeTourId(),
                resource.reportedByUserId(),
                resource.description(),
                resource.latitude(),
                resource.longitude(),
                resource.reportedAt(),
                resource.resolutionNote(),
        );

    }

    @DeleteMapping("/{id}")
        }
    }
}