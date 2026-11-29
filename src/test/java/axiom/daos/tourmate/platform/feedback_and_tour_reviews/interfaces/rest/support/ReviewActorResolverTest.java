package axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.support;

import axiom.daos.tourmate.platform.iam.interfaces.acl.IamContextFacade;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for tourist authentication and review ownership.
 */
@ExtendWith(MockitoExtension.class)
class ReviewActorResolverTest {

    private static final String USERNAME = "tourist@example.com";
    private static final Long TOURIST_ID = 1L;

    @Mock
    private IamContextFacade iamContextFacade;

    private ReviewActorResolver resolver;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        resolver = new ReviewActorResolver(iamContextFacade);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate(String role) {
        var authentication = new UsernamePasswordAuthenticationToken(
                USERNAME,
                null,
                List.of(new SimpleGrantedAuthority(role))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Test
    void shouldRejectMissingAuthentication() {
        assertTrue(resolver.resolveTouristId().isEmpty());
        verifyNoInteractions(iamContextFacade);
    }

    @Test
    void shouldRejectUnauthenticatedUser() {
        var authentication = new UsernamePasswordAuthenticationToken(
                USERNAME, "test-password"
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        assertTrue(resolver.resolveTouristId().isEmpty());
        verifyNoInteractions(iamContextFacade);
    }

    @Test
    void shouldRejectAnonymousUser() {
        var authentication = new AnonymousAuthenticationToken(
                "test-key",
                "anonymousUser",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        assertTrue(resolver.resolveTouristId().isEmpty());
        verifyNoInteractions(iamContextFacade);
    }

    @Test
    void shouldRejectAdministrator() {
        authenticate("ROLE_ADMIN");
        assertTrue(resolver.resolveTouristId().isEmpty());
    }

    @Test
    void shouldRejectTourGuide() {
        authenticate("ROLE_TOUR_GUIDE");
        assertTrue(resolver.resolveTouristId().isEmpty());
    }

    @Test
    void shouldRejectAgencyOwner() {
        authenticate("ROLE_AGENCY_OWNER");
        assertTrue(resolver.resolveTouristId().isEmpty());
    }

    @Test
    void shouldResolveAuthenticatedTouristId() {
        authenticate("ROLE_USER");
        when(iamContextFacade.fetchUserIdByUsername(USERNAME))
                .thenReturn(TOURIST_ID);

        assertEquals(Optional.of(TOURIST_ID), resolver.resolveTouristId());
        verify(iamContextFacade).fetchUserIdByUsername(USERNAME);
    }

    @Test
    void shouldRejectUnknownTourist() {
        authenticate("ROLE_USER");
        when(iamContextFacade.fetchUserIdByUsername(USERNAME))
                .thenReturn(0L);

        assertTrue(resolver.resolveTouristId().isEmpty());
    }

    @Test
    void shouldRejectNullTouristId() {
        authenticate("ROLE_USER");
        when(iamContextFacade.fetchUserIdByUsername(USERNAME))
                .thenReturn(null);

        assertTrue(resolver.resolveTouristId().isEmpty());
    }

    @Test
    void shouldRejectNegativeTouristId() {
        authenticate("ROLE_USER");
        when(iamContextFacade.fetchUserIdByUsername(USERNAME))
                .thenReturn(-1L);

        assertTrue(resolver.resolveTouristId().isEmpty());
    }

    @Test
    void shouldRecognizeReviewOwner() {
        authenticate("ROLE_USER");
        when(iamContextFacade.fetchUserIdByUsername(USERNAME))
                .thenReturn(TOURIST_ID);

        assertTrue(resolver.isOwner(TOURIST_ID));
    }

    @Test
    void shouldRejectDifferentReviewOwner() {
        authenticate("ROLE_USER");
        when(iamContextFacade.fetchUserIdByUsername(USERNAME))
                .thenReturn(TOURIST_ID);

        assertFalse(resolver.isOwner(2L));
    }
}
