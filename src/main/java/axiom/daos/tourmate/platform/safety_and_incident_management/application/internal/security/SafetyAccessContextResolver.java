package axiom.daos.tourmate.platform.safety_and_incident_management.application.internal.security;

import axiom.daos.tourmate.platform.iam.interfaces.acl.IamContextFacade;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collections;
import java.util.Optional;

@Component
public class SafetyAccessContextResolver {

    private static final String HEADER_SAFETY_ROLE = "X-Safety-Role";
    private static final String HEADER_SAFETY_USER_ID = "X-Safety-User-Id";

    private final IamContextFacade iamContextFacade;
    private final SafetyActorRole unauthenticatedRole;
    private final Long defaultUnauthenticatedUserId;

    public SafetyAccessContextResolver(
            IamContextFacade iamContextFacade,
            @Value("${safety.access.unauthenticated-role:ROLE_ADMIN}") String unauthenticatedRoleName,
            @Value("${safety.access.default-unauthenticated-user-id:0}") Long defaultUnauthenticatedUserId
    ) {
        this.iamContextFacade = iamContextFacade;
        this.unauthenticatedRole = SafetyActorRole.fromAuthorityName(unauthenticatedRoleName)
                .orElse(SafetyActorRole.ROLE_ADMIN);
        this.defaultUnauthenticatedUserId = defaultUnauthenticatedUserId != null && defaultUnauthenticatedUserId > 0L
                ? defaultUnauthenticatedUserId
                : 0L;
    }

    public SafetyAccessContext resolveCurrentContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Optional<HttpServletRequest> requestOpt = currentHttpRequest();

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {

            String username = authentication.getName();
            Long resolvedUserId = (username != null && !username.isBlank())
                    ? iamContextFacade.fetchUserIdByUsername(username)
                    : 0L;

            SafetyActorRole resolvedRole = SafetyActorRole
                    .highestFromAuthorities(authentication.getAuthorities())
                    .orElse(SafetyActorRole.ROLE_USER);

            return new SafetyAccessContext(
                    true,
                    username,
                    resolvedUserId,
                    resolvedRole,
                    Collections.emptySet()
            );
        }

  SafetyActorRole fallbackRole = requestOpt
                .map(req -> req.getHeader(HEADER_SAFETY_ROLE))
                .flatMap(SafetyActorRole::fromAuthorityName)
                .orElse(unauthenticatedRole);

        Long fallbackUserId = requestOpt
                .map(req -> req.getHeader(HEADER_SAFETY_USER_ID))
                .flatMap(this::parsePositiveLong)
                .orElse(defaultUnauthenticatedUserId);

        return new SafetyAccessContext(
                false,
                null,
                fallbackUserId,
                fallbackRole,
                Collections.emptySet()
        );
    }

    private Optional<Long> parsePositiveLong(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        try {
            long value = Long.parseLong(raw.trim());
            return value > 0L ? Optional.of(value) : Optional.empty();
        } catch (NumberFormatException ignored) {
            return Optional.empty();
        }
    }

    private Optional<HttpServletRequest> currentHttpRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return Optional.of(attrs.getRequest());
        }
        return Optional.empty();
    }
}