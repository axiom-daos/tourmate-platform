package axiom.daos.tourmate.platform.safety_and_incident_management.interfaces.rest;

import axiom.daos.tourmate.platform.safety_and_incident_management.domain.services.SafetyAlertEvaluator;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.LocationReportJpaEntity;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories.LocationReportJpaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@Tag(name = "Safety Monitoring", description = "Persistent Location & Safety Alert Evaluation Endpoints")
public class SafetyMonitoringController {

    public record LocationReportRequest(
            @Nullable @Positive Long expeditionId,
            @Nullable @Positive Long userId,
            @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
            @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
            @Nullable @DecimalMin("0.0") Double distanceFromRouteMeters,
            @Nullable @Positive Integer heartRate,
            @Nullable @DecimalMin("0") @DecimalMax("100") Integer bloodOxygen,
            @Nullable String connectivity,
            @Nullable Instant lastSyncAt
    ) {}

    public record LocationReportResponse(
            Long id,
            @Nullable Long expeditionId,
            @Nullable Long userId,
            Double latitude,
            Double longitude,
            @Nullable Double distanceFromRouteMeters,
            @Nullable Integer heartRate,
            @Nullable Integer bloodOxygen,
            @Nullable String connectivity,
            @Nullable Instant lastSyncAt,
            List<SafetyAlertEvaluator.EvaluatedAlert> activeAlerts
    ) {}

    private final LocationReportJpaRepository locationRepository;

    public SafetyMonitoringController(LocationReportJpaRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @GetMapping
    @Operation(summary = "Get all location reports", description = "Retrieves persisted location reports with evaluated safety alerts.")
    public ResponseEntity<List<LocationReportResponse>> getAllLocations(@RequestParam(required = false) Long expeditionId) {
        List<LocationReportJpaEntity> entities = expeditionId != null
                ? locationRepository.findAllByExpeditionId(expeditionId)
                : locationRepository.findAll();
        return ResponseEntity.ok(entities.stream().map(this::toResponse).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get location report by ID")
    public ResponseEntity<LocationReportResponse> getLocationById(@PathVariable Long id) {
        return locationRepository.findById(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create location report", description = "Persists a location report and evaluates safety alerts.")
    public ResponseEntity<LocationReportResponse> createLocation(@Valid @RequestBody LocationReportRequest request) {
        LocationReportJpaEntity entity = new LocationReportJpaEntity();
        applyRequest(entity, request);
        LocationReportJpaEntity saved = locationRepository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update location report")
    public ResponseEntity<LocationReportResponse> updateLocation(
            @PathVariable Long id,
            @Valid @RequestBody LocationReportRequest request
    ) {
        return locationRepository.findById(id)
                .map(existing -> {
                    applyRequest(existing, request);
                    return ResponseEntity.ok(toResponse(locationRepository.save(existing)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete location report")
    public ResponseEntity<Void> deleteLocation(@PathVariable Long id) {
        if (!locationRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        locationRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void applyRequest(LocationReportJpaEntity entity, LocationReportRequest request) {
        entity.setExpeditionId(request.expeditionId());
        entity.setUserId(request.userId());
        entity.setLatitude(request.latitude());
        entity.setLongitude(request.longitude());
        entity.setDistanceFromRouteMeters(request.distanceFromRouteMeters());
        entity.setHeartRate(request.heartRate());
        entity.setBloodOxygen(request.bloodOxygen());
        entity.setConnectivity(request.connectivity());
        entity.setLastSyncAt(request.lastSyncAt() != null ? request.lastSyncAt() : Instant.now());
    }

    private LocationReportResponse toResponse(LocationReportJpaEntity entity) {
        Instant syncRef = entity.getLastSyncAt() != null ? entity.getLastSyncAt() : Instant.now();
        List<SafetyAlertEvaluator.EvaluatedAlert> alerts = SafetyAlertEvaluator.evaluate(
                entity.getDistanceFromRouteMeters(),
                entity.getHeartRate(),
                entity.getBloodOxygen(),
                entity.getConnectivity(),
                syncRef,
                Instant.now()
        );
        return new LocationReportResponse(
                entity.getId(),
                entity.getExpeditionId(),
                entity.getUserId(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getDistanceFromRouteMeters(),
                entity.getHeartRate(),
                entity.getBloodOxygen(),
                entity.getConnectivity(),
                entity.getLastSyncAt(),
                alerts
        );
    }
}