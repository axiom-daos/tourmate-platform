package axiom.daos.tourmate.platform.safety_and_incident_management.application.internal.security;

import axiom.daos.tourmate.platform.iam.domain.model.valueobjects.Roles;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public enum SafetyActorRole {
    ROLE_ADMIN(400),
    ROLE_AGENCY_OWNER(300),
    ROLE_TOUR_GUIDE(200),
    ROLE_USER(100);

    private final int privilegeLevel;

    SafetyActorRole(int privilegeLevel) {
        this.privilegeLevel = privilegeLevel;
    }

    public int privilegeLevel() {
        return privilegeLevel;
    }

    public boolean isAdmin() {
        return this == ROLE_ADMIN;
    }

    public boolean isAgencyOwner() {
        return this == ROLE_AGENCY_OWNER;
    }

    public boolean isTourGuide() {
        return this == ROLE_TOUR_GUIDE;
    }

    public boolean isStandardUser() {
        return this == ROLE_USER;
    }

    public boolean hasManagementPrivilege() {
        return this == ROLE_ADMIN || this == ROLE_AGENCY_OWNER || this == ROLE_TOUR_GUIDE;
    }

    public boolean canExportMonitoringCsv() {
        return this == ROLE_ADMIN || this == ROLE_AGENCY_OWNER || this == ROLE_TOUR_GUIDE;
    }

    public static Optional<SafetyActorRole> fromAuthorityName(String rawAuthority) {
        if (rawAuthority == null || rawAuthority.isBlank()) {
            return Optional.empty();
        }
        String normalized = rawAuthority.trim().toUpperCase(Locale.ROOT);
        if (!normalized.startsWith("ROLE_")) {
            normalized = "ROLE_" + normalized;
        }
        for (SafetyActorRole role : values()) {
            if (role.name().equals(normalized)) {
                return Optional.of(role);
            }
        }
        try {
            Roles iamRole = Roles.valueOf(normalized);
            return Optional.of(SafetyActorRole.valueOf(iamRole.name()));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    public static Optional<SafetyActorRole> highestFromAuthorities(Collection<? extends GrantedAuthority> authorities) {
        if (authorities == null || authorities.isEmpty()) {
            return Optional.empty();
        }
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .map(SafetyActorRole::fromAuthorityName)
                .flatMap(Optional::stream)
                .max(Comparator.comparingInt(SafetyActorRole::privilegeLevel));
    }

    public static SafetyActorRole orDefault(SafetyActorRole candidate, SafetyActorRole fallback) {
        return candidate != null ? candidate : Objects.requireNonNull(fallback);
    }
}