package axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest;

import axiom.daos.tourmate.platform.shared.interfaces.rest.resources.MessageResource;
import axiom.daos.tourmate.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import axiom.daos.tourmate.platform.tourmonitoring.application.commandservices.TourGuideCommandService;
import axiom.daos.tourmate.platform.tourmonitoring.application.queryservices.TourGuideQueryService;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands.DeleteTourGuideCommand;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.queries.GetAllTourGuidesQuery;
import axiom.daos.tourmate.platform.tourmonitoring.domain.model.queries.GetTourGuideByIdQuery;
import axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.resources.CreateTourGuideResource;
import axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.resources.TourGuidesResource;
import axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.resources.TourGuidesResource.TourGuideResource;
import axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.resources.UpdateTourGuideResource;
import axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.transform.CreateTourGuideCommandFromResourceAssembler;
import axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.transform.TourGuideResourceFromEntityAssembler;
import axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.transform.UpdateTourGuideCommandFromResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/tour-guides", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Tour Guides", description = "Tour guide CRUD endpoints")
public class TourGuidesController {

    private final TourGuideCommandService commandService;
    private final TourGuideQueryService queryService;

    public TourGuidesController(
            TourGuideCommandService commandService,
            TourGuideQueryService queryService
    ) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @PostMapping
    @Operation(summary = "Create tour guide")
    public ResponseEntity<?> createTourGuide(@Valid @RequestBody CreateTourGuideResource resource) {
        var command = CreateTourGuideCommandFromResourceAssembler.toCommandFromResource(resource);
        var result = commandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                TourGuideResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED
        );
    }

    @GetMapping
    @Operation(summary = "Get all tour guides")
    public ResponseEntity<TourGuidesResource> getAllTourGuides() {
        var resources = queryService.handle(new GetAllTourGuidesQuery()).stream()
                .map(TourGuideResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(new TourGuidesResource(resources));
    }

    @GetMapping("/{tourGuideId}")
    @Operation(summary = "Get tour guide by ID")
    public ResponseEntity<TourGuideResource> getTourGuideById(@PathVariable Long tourGuideId) {
        var tourGuide = queryService.handle(new GetTourGuideByIdQuery(tourGuideId));
        if (tourGuide.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(
                TourGuideResourceFromEntityAssembler.toResourceFromEntity(tourGuide.get())
        );
    }

    @PutMapping("/{tourGuideId}")
    @Operation(summary = "Update tour guide")
    public ResponseEntity<?> updateTourGuide(
            @PathVariable Long tourGuideId,
            @Valid @RequestBody UpdateTourGuideResource resource
    ) {
        var command = UpdateTourGuideCommandFromResourceAssembler
                .toCommandFromResource(tourGuideId, resource);
        var result = commandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                TourGuideResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK
        );
    }

    @DeleteMapping("/{tourGuideId}")
    @Operation(summary = "Delete tour guide")
    public ResponseEntity<?> deleteTourGuide(@PathVariable Long tourGuideId) {
        var result = commandService.handle(new DeleteTourGuideCommand(tourGuideId))
                .map(id -> new MessageResource("TourGuide with given id successfully deleted"));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                message -> message,
                HttpStatus.OK
        );
    }
}
