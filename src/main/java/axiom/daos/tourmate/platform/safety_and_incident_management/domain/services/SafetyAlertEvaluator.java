package axiom.daos.tourmate.platform.safety_and_incident_management.domain.services;

import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.AlertStatus;
import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.AlertType;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Domain evaluation rules for tour safety monitoring alerts aligned with the frontend dashboard.
 */
public final class SafetyAlertEvaluator {

    public static final double ROUTE_DEVIATION_THRESHOLD_METERS = 500.0;
    public static final int MAX_HEART_RATE = 120;
    public static final int MIN_HEART_RATE = 40;
    public static final int MIN_BLOOD_OXYGEN = 90;
    public static final long COMMUNICATION_TIMEOUT_MINUTES = 5L;

    public record EvaluatedAlert(
            AlertType type,
            AlertStatus status,
            String message
    ) {}

    private SafetyAlertEvaluator() {
    }

    public static List<EvaluatedAlert> evaluate(
            @Nullable Double distanceFromRouteMeters,
            @Nullable Integer heartRate,
            @Nullable Integer bloodOxygen,
            @Nullable String connectivity,
            @Nullable Instant lastSyncAt,
            Instant now
    ) {
        List<EvaluatedAlert> alerts = new ArrayList<>();

        if (distanceFromRouteMeters != null && distanceFromRouteMeters > ROUTE_DEVIATION_THRESHOLD_METERS) {
            alerts.add(new EvaluatedAlert(
                    AlertType.ROUTE_DEVIATION,
                    AlertStatus.ACTIVE,
                    "Route deviation of %.1f m exceeds %.0f m limit".formatted(
                            distanceFromRouteMeters,
                            ROUTE_DEVIATION_THRESHOLD_METERS
                    )
            ));
        }

        boolean criticalHeartRate = heartRate != null && (heartRate >= MAX_HEART_RATE || heartRate <= MIN_HEART_RATE);
        boolean criticalOxygen = bloodOxygen != null && bloodOxygen < MIN_BLOOD_OXYGEN;
        if (criticalHeartRate || criticalOxygen) {
            alerts.add(new EvaluatedAlert(
                    AlertType.HEALTH_CRITICAL,
                    AlertStatus.ACTIVE,
                    "Critical vital signs detected (heartRate=%s, bloodOxygen=%s)".formatted(heartRate, bloodOxygen)
            ));
        }

        boolean disconnected = "DISCONNECTED".equalsIgnoreCase(connectivity);
        boolean staleSync = lastSyncAt != null
                && Duration.between(lastSyncAt, now).toMinutes() > COMMUNICATION_TIMEOUT_MINUTES;
        if (disconnected || staleSync) {
            alerts.add(new EvaluatedAlert(
                    AlertType.COMMUNICATION_LOST,
                    AlertStatus.ACTIVE,
                    "Communication lost or sync delayed beyond %d minutes".formatted(COMMUNICATION_TIMEOUT_MINUTES)
            ));
        }

        return alerts;
    }
}