package axiom.daos.tourmate.platform.safety_and_incident_management.interfaces.rest;

import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.LocationReportJpaEntity;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.SafetyAlertJpaEntity;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.TelemetryRecordJpaEntity;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.entities.WearableRecordJpaEntity;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories.LocationReportJpaRepository;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories.SafetyAlertJpaRepository;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories.TelemetryRecordJpaRepository;
import axiom.daos.tourmate.platform.safety_and_incident_management.infrastructure.persistence.repositories.WearableRecordJpaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/safety-monitoring")
@Tag(name = "Safety Monitoring Summary", description = "Expedition Monitoring Snapshot and CSV Export")
public class SafetyMonitoringSummaryController {

    public record ExpeditionMonitoringSummary(
            Long expeditionId,
            List<LocationReportJpaEntity> locations,
            List<SafetyAlertJpaEntity> alerts,
            List<TelemetryRecordJpaEntity> telemetry,
            List<WearableRecordJpaEntity> wearables
    ) {}

    private final LocationReportJpaRepository locationRepository;
    private final SafetyAlertJpaRepository alertRepository;
    private final TelemetryRecordJpaRepository telemetryRepository;
    private final WearableRecordJpaRepository wearableRepository;

    public SafetyMonitoringSummaryController(
            LocationReportJpaRepository locationRepository,
            SafetyAlertJpaRepository alertRepository,
            TelemetryRecordJpaRepository telemetryRepository,
            WearableRecordJpaRepository wearableRepository
    ) {
        this.locationRepository = locationRepository;
        this.alertRepository = alertRepository;
        this.telemetryRepository = telemetryRepository;
        this.wearableRepository = wearableRepository;
    }

    @GetMapping("/summary/{expeditionId}")
    @Operation(summary = "Get expedition safety summary")
    public ResponseEntity<ExpeditionMonitoringSummary> getSummary(@PathVariable Long expeditionId) {
        return ResponseEntity.ok(new ExpeditionMonitoringSummary(
                expeditionId,
                locationRepository.findAllByExpeditionId(expeditionId),
                alertRepository.findAllByExpeditionId(expeditionId),
                telemetryRepository.findAllByExpeditionId(expeditionId),
                wearableRepository.findAllByExpeditionId(expeditionId)
        ));
    }

    @GetMapping(value = "/export/{expeditionId}.csv", produces = "text/csv")
    @Operation(summary = "Export expedition safety alerts and locations as CSV")
    public ResponseEntity<byte[]> exportCsv(@PathVariable Long expeditionId) {
        StringBuilder csv = new StringBuilder();
        csv.append("recordType,id,expeditionId,userId,statusOrType,detailOrCoords\n");

        for (LocationReportJpaEntity loc : locationRepository.findAllByExpeditionId(expeditionId)) {
            csv.append("LOCATION,")
                    .append(loc.getId()).append(",")
                    .append(expeditionId).append(",")
                    .append(loc.getUserId() != null ? loc.getUserId() : "").append(",")
                    .append(loc.getConnectivity() != null ? escapeCsv(loc.getConnectivity()) : "").append(",")
                    .append(escapeCsv(loc.getLatitude() + "," + loc.getLongitude())).append("\n");
        }

        for (SafetyAlertJpaEntity alert : alertRepository.findAllByExpeditionId(expeditionId)) {
            csv.append("ALERT,")
                    .append(alert.getId()).append(",")
                    .append(expeditionId).append(",")
                    .append(alert.getUserId() != null ? alert.getUserId() : "").append(",")
                    .append(alert.getType()).append(" (").append(alert.getStatus()).append("),")
                    .append(escapeCsv(alert.getMessage())).append("\n");
        }

        byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"expedition-" + expeditionId + "-safety.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(bytes);
    }

    private static String escapeCsv(String value) {
        String sanitized = value.replace("\"", "\"\"");
        return "\"" + sanitized + "\"";
    }
}