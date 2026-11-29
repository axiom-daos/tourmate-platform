package axiom.daos.tourmate.platform.safety_and_incident_management.application.internal.security;

public class SafetyAccessDeniedException extends RuntimeException {

    private final SafetyActorRole role;
    private final String operation;

    public SafetyAccessDeniedException(SafetyActorRole role, String operation, String message) {
        super(message);
        this.role = role;
        this.operation = operation;
    }

    public SafetyActorRole getRole() {
        return role;
    }

    public String getOperation() {
        return operation;
    }
}