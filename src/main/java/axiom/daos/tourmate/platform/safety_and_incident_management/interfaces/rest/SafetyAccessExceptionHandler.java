package axiom.daos.tourmate.platform.safety_and_incident_management.interfaces.rest;

import axiom.daos.tourmate.platform.safety_and_incident_management.application.internal.security.SafetyAccessDeniedException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice(basePackages = "axiom.daos.tourmate.platform.safety_and_incident_management")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SafetyAccessExceptionHandler {

    @ExceptionHandler(SafetyAccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(SafetyAccessDeniedException ex) {
        Map<String, Object> body = Map.of(
                "timestamp", Instant.now().toString(),
                "status", HttpStatus.FORBIDDEN.value(),
                "error", "Forbidden",
                "role", ex.getRole() != null ? ex.getRole().name() : "UNKNOWN",
                "operation", ex.getOperation() != null ? ex.getOperation() : "unknown",
                "message", ex.getMessage()
        );
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}