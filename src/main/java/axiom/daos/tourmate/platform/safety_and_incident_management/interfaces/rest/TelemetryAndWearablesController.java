package axiom.daos.tourmate.platform.safety_and_incident_management.interfaces.rest;

import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.AlertStatus;
import axiom.daos.tourmate.platform.safety_and_incident_management.domain.services.SafetyAlertEvaluator;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.SafetyAlertJpaEntity;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.TelemetryRecordJpaEntity;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.WearableRecordJpaEntity;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories.SafetyAlertJpaRepository;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories.TelemetryRecordJpaRepository;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories.WearableRecordJpaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Telemetry & Wearables", description = "Endpoints for Telemetry and Wearable Devices")
public class TelemetryAndWearablesController {

    public record TelemetryRequest(
            @Nullable @Positive Long expeditionId,
            @Nullable @Positive Long userId,
            @Nullable @DecimalMin("1") @DecimalMax("300") Integer heartRate,
            @Nullable @DecimalMin("0") @DecimalMax("100") Integer bloodOxygen,
            @Nullable @Size(max = 32) String connectivity,
            @Nullable @DecimalMin("0.0") Double distanceFromRouteMeters,
            @Nullable Instant recordedAt
    ) {}

    public record WearableRequest(
            @Nullable @Positive Long expeditionId,
            @Nullable @Positive Long userId,
            @NotBlank @Size(max = 120) String deviceSerial,
            @Nullable @DecimalMin("0") @DecimalMax("100") Integer batteryLevel,
            @Nullable @Size(max = 32) String status,
            @Nullable Instant lastSyncedAt
    ) {}

    private final TelemetryRecordJpaRepository telemetryRepository;
    private final WearableRecordJpaRepository wearableRepository;
    private final SafetyAlertJpaRepository alertRepository;

    public TelemetryAndWearablesController(
            TelemetryRecordJpaRepository telemetryRepository,
            WearableRecordJpaRepository wearableRepository,
            SafetyAlertJpaRepository alertRepository
    ) {
        this.telemetryRepository = telemetryRepository;
        this.wearableRepository = wearableRepository;
        this.alertRepository = alertRepository;
    }

    @GetMapping("/telemetry")
    @Operation(summary = "List telemetry records")
    public ResponseEntity<List<TelemetryRecordJpaEntity>> getTelemetry(@RequestParam(required = false) Long expeditionId) {
        List<TelemetryRecordJpaEntity> records = expeditionId != null
                ? telemetryRepository.findAllByExpeditionId(expeditionId)
                : telemetryRepository.findAll();
        return ResponseEntity.ok(records);
    }

    @PostMapping("/telemetry")
    @Operation(summary = "Record telemetry and auto-generate alerts when thresholds are breached")
    @Transactional
    public ResponseEntity<TelemetryRecordJpaEntity> createTelemetry(@Valid @RequestBody TelemetryRequest request) {
        Instant now = Instant.now();
        TelemetryRecordJpaEntity entity = new TelemetryRecordJpaEntity();
        entity.setExpeditionId(request.expeditionId());
        entity.setUserId(request.userId());
        entity.setHeartRate(request.heartRate());
        entity.setBloodOxygen(request.bloodOxygen());
        entity.setConnectivity(request.connectivity());
        entity.setRecordedAt(request.recordedAt() != null ? request.recordedAt() : now);

        TelemetryRecordJpaEntity saved = telemetryRepository.save(entity);

        List<SafetyAlertEvaluator.EvaluatedAlert> triggered = SafetyAlertEvaluator.evaluate(
                request.distanceFromRouteMeters(),
                request.heartRate(),
                request.bloodOxygen(),
                request.connectivity(),
                entity.getRecordedAt(),
                now
        );
        for (SafetyAlertEvaluator.EvaluatedAlert alert : triggered) {
            SafetyAlertJpaEntity alertEntity = new SafetyAlertJpaEntity();
            alertEntity.setExpeditionId(request.expeditionId());
            alertEntity.setUserId(request.userId());
            alertEntity.setType(alert.type());
            alertEntity.setStatus(AlertStatus.ACTIVE);
            alertEntity.setMessage(alert.message());
            alertRepository.save(alertEntity);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/wearables")
    @Operation(summary = "List wearable devices")
    public ResponseEntity<List<WearableRecordJpaEntity>> getWearables(@RequestParam(required = false) Long expeditionId) {
        List<WearableRecordJpaEntity> records = expeditionId != null
                ? wearableRepository.findAllByExpeditionId(expeditionId)
                : wearableRepository.findAll();
        return ResponseEntity.ok(records);
    }

    @PostMapping("/wearables")
    @Operation(summary = "Register wearable device")
    public ResponseEntity<WearableRecordJpaEntity> createWearable(@Valid @RequestBody WearableRequest request) {
        WearableRecordJpaEntity entity = new WearableRecordJpaEntity();
        entity.setExpeditionId(request.expeditionId());
        entity.setUserId(request.userId());
        entity.setDeviceSerial(request.deviceSerial().trim());
        entity.setBatteryLevel(request.batteryLevel());
        entity.setStatus(request.status() != null && !request.status().isBlank() ? request.status().trim().toUpperCase() : "ACTIVE");
        entity.setLastSyncedAt(request.lastSyncedAt() != null ? request.lastSyncedAt() : Instant.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(wearableRepository.save(entity));
    }

    @DeleteMapping("/wearables/{id}")
    @Operation(summary = "Delete wearable device")
    public ResponseEntity<Void> deleteWearable(@PathVariable Long id) {
        if (!wearableRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        wearableRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}