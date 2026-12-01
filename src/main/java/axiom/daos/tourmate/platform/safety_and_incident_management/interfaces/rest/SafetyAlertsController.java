package axiom.daos.tourmate.platform.safety_and_incident_management.interfaces.rest;

import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.AlertStatus;
import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.AlertType;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.SafetyAlertJpaEntity;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories.SafetyAlertJpaRepository;
import axiom.daos.tourmate.platform.shared.application.result.ApplicationError;
import axiom.daos.tourmate.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/alerts")
@Tag(name = "Safety Alerts", description = "Alert Lifecycle Endpoints (ACTIVE, ACKNOWLEDGED, RESOLVED)")
public class SafetyAlertsController {

    public record CreateAlertRequest(
            @Nullable @Positive Long expeditionId,
            @Nullable @Positive Long userId,
            @Nullable @Positive Long incidentId,
            @NotNull
            AlertType type,
            @NotBlank @Size(max = 500) String message
    ) {}

    public record AlertResponse(
            Long id,
            @Nullable Long expeditionId,
            @Nullable Long userId,
            @Nullable Long incidentId,
            AlertType type,
            AlertStatus status,
            String message,
            @Nullable Instant acknowledgedAt,
            @Nullable Instant resolvedAt
    ) {}

    private final SafetyAlertJpaRepository alertRepository;

    public SafetyAlertsController(SafetyAlertJpaRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @GetMapping
    @Operation(summary = "List alerts", description = "Lists alerts optionally filtered by expeditionId or status.")
    public ResponseEntity<List<AlertResponse>> getAlerts(
            @RequestParam(required = false) Long expeditionId,
            @RequestParam(required = false) AlertStatus status
    ) {
        List<SafetyAlertJpaEntity> items;
        if (expeditionId != null) {
            items = status != null
                    ? alertRepository.findAllByExpeditionIdAndStatus(expeditionId, status)
                    : alertRepository.findAllByExpeditionId(expeditionId);
        } else if (status != null) {
            items = alertRepository.findAllByStatus(status);
        } else {
            items = alertRepository.findAll();
        }
        return ResponseEntity.ok(items.stream().map(this::toResponse).toList());
    }

    @PostMapping
    @Operation(summary = "Create alert", description = "Creates a new safety alert in ACTIVE status.")
    public ResponseEntity<AlertResponse> createAlert(@Valid @RequestBody CreateAlertRequest request) {
        SafetyAlertJpaEntity entity = new SafetyAlertJpaEntity();
        entity.setExpeditionId(request.expeditionId());
        entity.setUserId(request.userId());
        entity.setIncidentId(request.incidentId());
        entity.setType(request.type());
        entity.setStatus(AlertStatus.ACTIVE);
        entity.setMessage(request.message().trim());
        SafetyAlertJpaEntity saved = alertRepository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PatchMapping("/{id}/acknowledge")
    @Operation(summary = "Acknowledge alert", description = "Transitions an alert to ACKNOWLEDGED.")
    public ResponseEntity<?> acknowledgeAlert(@PathVariable Long id) {
        return alertRepository.findById(id)
                .<ResponseEntity<?>>map(entity -> {
                    try {
                        entity.acknowledge();
                        return ResponseEntity.ok(toResponse(alertRepository.save(entity)));
                    } catch (IllegalStateException ex) {
                        return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                                ApplicationError.businessRuleViolation("alert-status-transition", ex.getMessage())
                        );
                    }
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/resolve")
    @Operation(summary = "Resolve alert", description = "Transitions an alert to RESOLVED.")
    public ResponseEntity<?> resolveAlert(@PathVariable Long id) {
        return alertRepository.findById(id)
                .map(entity -> {
                    entity.resolve();
                    return ResponseEntity.ok(toResponse(alertRepository.save(entity)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete alert")
    public ResponseEntity<Void> deleteAlert(@PathVariable Long id) {
        if (!alertRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        alertRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private AlertResponse toResponse(SafetyAlertJpaEntity entity) {
        return new AlertResponse(
                entity.getId(),
                entity.getExpeditionId(),
                entity.getUserId(),
                entity.getIncidentId(),
                entity.getType(),
                entity.getStatus(),
                entity.getMessage(),
                entity.getAcknowledgedAt(),
                entity.getResolvedAt()
        );
    }
}