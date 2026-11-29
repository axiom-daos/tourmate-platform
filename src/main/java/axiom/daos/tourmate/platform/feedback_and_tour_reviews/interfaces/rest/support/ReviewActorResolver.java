package axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.support;

import axiom.daos.tourmate.platform.iam.interfaces.acl.IamContextFacade;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Resolves the authenticated tourist for review operations.
 */
@Component
public class ReviewActorResolver {

    private final IamContextFacade iamContextFacade;

    public ReviewActorResolver(IamContextFacade iamContextFacade) {
        this.iamContextFacade = iamContextFacade;
    }

    /**
     * Obtains the authenticated tourist identifier.
     */
    public Optional<Long> resolveTouristId() {

        var authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            return Optional.empty();
        }

        boolean isTourist = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_USER"));

        if (!isTourist) {
            return Optional.empty();
        }

        Long userId = iamContextFacade.fetchUserIdByUsername(
                authentication.getName()
        );

        if (userId == null || userId <= 0) {
            return Optional.empty();
        }

        return Optional.of(userId);
    }

    /**
     * Checks whether the authenticated tourist owns a review.
     */
    public boolean isOwner(Long userId) {

        return resolveTouristId()
                .filter(id -> id.equals(userId))
                .isPresent();
    }
}