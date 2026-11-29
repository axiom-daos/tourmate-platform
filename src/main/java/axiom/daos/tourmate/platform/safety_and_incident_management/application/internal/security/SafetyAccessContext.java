package axiom.daos.tourmate.platform.safety_and_incident_management.application.internal.security;

import java.util.Collections;
import java.util.Set;

public record SafetyAccessContext(
        boolean authenticated,
        String username,
        Long userId,
        SafetyActorRole role,
        Set<Long> assignedExpeditionIds
) {
    public SafetyAccessContext {
        role = role != null ? role : SafetyActorRole.ROLE_USER;
        userId = userId != null ? userId : 0L;
        assignedExpeditionIds = assignedExpeditionIds != null
                ? Set.copyOf(assignedExpeditionIds)
                : Collections.emptySet();
    }

    public boolean hasUserId() {
        return userId != null && userId > 0L;
    }

    public boolean hasAssignedExpeditions() {
        return !assignedExpeditionIds.isEmpty();
    }
}