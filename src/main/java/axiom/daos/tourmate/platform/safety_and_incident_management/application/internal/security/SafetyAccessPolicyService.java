package axiom.daos.tourmate.platform.safety_and_incident_management.application.internal.security;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Function;

@Service
public class SafetyAccessPolicyService {

    public <T> List<T> filterByScope(
            SafetyAccessContext context,
            List<T> items,
            Function<T, Long> ownerUserIdExtractor,
            Function<T, Long> expeditionIdExtractor
    ) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }

        SafetyActorRole role = context.role();
        if (role.isAdmin() || role.isAgencyOwner()) {
            return items;
        }

        if (role.isTourGuide()) {
            if (!context.hasAssignedExpeditions()) {
                return items;
            }
            return items.stream()
                    .filter(item -> {
                        Long expId = expeditionIdExtractor != null ? expeditionIdExtractor.apply(item) : null;
                        Long ownerId = ownerUserIdExtractor != null ? ownerUserIdExtractor.apply(item) : null;
                        boolean matchesExpedition = expId != null && context.assignedExpeditionIds().contains(expId);
                        boolean matchesOwner = context.hasUserId() && context.userId().equals(ownerId);
                        return matchesExpedition || matchesOwner;
                    })
                    .toList();
        }

        if (!context.hasUserId()) {
            return List.of();
        }
        return items.stream()
                .filter(item -> {
                    Long ownerId = ownerUserIdExtractor != null ? ownerUserIdExtractor.apply(item) : null;
                    return context.userId().equals(ownerId);
                })
                .toList();
    }

    public void assertCanAccessResource(
            SafetyAccessContext context,
            Long resourceOwnerUserId,
            Long resourceExpeditionId,
            String operationName
    ) {
        SafetyActorRole role = context.role();
        if (role.isAdmin() || role.isAgencyOwner()) {
            return;
        }

        if (role.isTourGuide()) {
            if (context.hasAssignedExpeditions() && resourceExpeditionId != null) {
                if (context.assignedExpeditionIds().contains(resourceExpeditionId)) {
                    return;
                }
                if (context.hasUserId() && context.userId().equals(resourceOwnerUserId)) {
                    return;
                }
                throw new SafetyAccessDeniedException(
                        role,
                        operationName,
                        "Tour guide is not assigned to expedition " + resourceExpeditionId
                );
            }
            return;
        }

        if (!context.hasUserId() || resourceOwnerUserId == null || !context.userId().equals(resourceOwnerUserId)) {
            throw new SafetyAccessDeniedException(
                    role,
                    operationName,
                    "User role is only allowed to access its own safety records"
            );
        }
    }

    public void assertCanManageAlertStatus(
            SafetyAccessContext context,
            Long alertOwnerUserId,
            Long alertExpeditionId
    ) {
        SafetyActorRole role = context.role();
        if (role.isStandardUser()) {
            throw new SafetyAccessDeniedException(
                    role,
                    "manage-alert-status",
                    "Standard users cannot acknowledge or resolve safety alerts"
            );
        }
        assertCanAccessResource(context, alertOwnerUserId, alertExpeditionId, "manage-alert-status");
    }

    public void assertCanExportMonitoringCsv(SafetyAccessContext context) {
        if (!context.role().canExportMonitoringCsv()) {
            throw new SafetyAccessDeniedException(
                    context.role(),
                    "export-monitoring-csv",
                    "Current role is not permitted to export monitoring CSV reports"
            );
        }
    }

    public void assertCanDeleteSafetyRecord(
            SafetyAccessContext context,
            Long resourceOwnerUserId,
            Long resourceExpeditionId
    ) {
        if (context.role().isStandardUser()) {
            throw new SafetyAccessDeniedException(
                    context.role(),
                    "delete-safety-record",
                    "Standard users cannot delete safety or incident records"
            );
        }
        assertCanAccessResource(context, resourceOwnerUserId, resourceExpeditionId, "delete-safety-record");
    }
}