package axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.application.commandservices.ReviewCommandService;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.application.queryservices.ReviewQueryService;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.commands.DeleteReviewCommand;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.commands.UpdateReviewCommand;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.queries.GetAllReviewsQuery;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.queries.GetReviewByIdQuery;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.queries.GetReviewsByTourIdQuery;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.queries.GetTourReviewStatisticsQuery;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.support.ReviewActorResolver;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.resources.CreateReviewResource;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.resources.UpdateReviewResource;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.resources.TourReviewStatisticsResource;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.transform.CreateReviewCommandFromResourceAssembler;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.transform.ReviewResourceFromEntityAssembler;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.transform.TourReviewStatisticsResourceFromEntityAssembler;

import axiom.daos.tourmate.platform.shared.application.result.ApplicationError;
import axiom.daos.tourmate.platform.shared.application.result.Result;
import axiom.daos.tourmate.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import axiom.daos.tourmate.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.function.Supplier;

/**
 * Controlador REST para gestionar reseñas turísticas.
 */
@RestController
@RequestMapping(
        value = "/api/v1/reviews",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@Tag(name = "Reviews", description = "Tour review management endpoints")
public class ReviewsController {

    private final ReviewCommandService commandService;
    private final ReviewQueryService queryService;
    private final ReviewActorResolver actorResolver;

    public ReviewsController(
            ReviewCommandService commandService,
            ReviewQueryService queryService,
            ReviewActorResolver actorResolver
    ) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.actorResolver = actorResolver;
    }

    /**
     * Obtiene todas las reseñas o filtra por tour.
     */
    @GetMapping
    @Operation(summary = "Get all reviews")
    public ResponseEntity<?> getReviews(
            @RequestParam(required = false) Long tourId
    ) {

        return executeSafely(() -> {

            var reviews = tourId == null
                    ? queryService.handle(new GetAllReviewsQuery())
                    : queryService.handle(
                    new GetReviewsByTourIdQuery(tourId)
            );

            var resources = reviews.stream()
                    .map(ReviewResourceFromEntityAssembler::toResourceFromEntity)
                    .toList();

            return ResponseEntity.ok(resources);
        });
    }

    /**
     * Obtiene una reseña por su identificador.
     */
    @GetMapping("/{reviewId}")
    @Operation(summary = "Get review by ID")
    public ResponseEntity<?> getReviewById(
            @PathVariable Long reviewId
    ) {

        return executeSafely(() -> {

            var review = queryService.handle(
                    new GetReviewByIdQuery(reviewId)
            );

            if (review.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(
                    ReviewResourceFromEntityAssembler
                            .toResourceFromEntity(review.get())
            );
        });
    }

    /**
     * Obtiene las estadísticas de calificaciones de un tour.
     */
    @GetMapping("/tour/{tourId}/statistics")
    @Operation(summary = "Get review statistics by tour ID")
    public ResponseEntity<?> getTourReviewStatistics(
            @PathVariable Long tourId
    ) {
        return executeSafely(() -> {
            var statistics = queryService.handle(
                    new GetTourReviewStatisticsQuery(tourId)
            );

            TourReviewStatisticsResource resource =
                    TourReviewStatisticsResourceFromEntityAssembler
                            .toResourceFromEntity(statistics);

            return ResponseEntity.ok(resource);
        });
    }

    /**
     * Registra una nueva reseña.
     */
    @PostMapping
    @Operation(summary = "Create a new review", description = "Requires an authenticated tourist publishing with their own user ID.")
    public ResponseEntity<?> createReview(
            @RequestBody CreateReviewResource resource
    ) {

        return executeSafely(() -> {

            var actorId = actorResolver.resolveTouristId();
            if (actorId.isEmpty()) {
                return touristAccessDenied();
            }

            // Never allow a tourist to publish on behalf of another user.
            if (!actorId.get().equals(resource.userId())) {
                return forbidden("Solo puedes publicar reseñas con tu propio usuario.");
            }

            var command = CreateReviewCommandFromResourceAssembler
                    .toCommandFromResource(resource);

            var result = commandService.handle(command);

            return ResponseEntityAssembler
                    .toResponseEntityFromResult(
                            result,
                            ReviewResourceFromEntityAssembler::toResourceFromEntity,
                            HttpStatus.CREATED
                    );
        });
    }

    /**
     * Actualiza solamente la calificación.
     */
    @PutMapping("/{reviewId}")
    @Operation(summary = "Update a review", description = "Only the authenticated tourist who owns the review can update it.")
    public ResponseEntity<?> updateReview(
            @PathVariable Long reviewId,
            @RequestBody UpdateReviewResource resource
    ) {

        return executeSafely(() -> {

            var actorId = actorResolver.resolveTouristId();
            if (actorId.isEmpty()) {
                return touristAccessDenied();
            }

            var review = queryService.handle(new GetReviewByIdQuery(reviewId));
            if (review.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            if (!actorId.get().equals(review.get().getUserId())) {
                return forbidden("Solo puedes gestionar tus propias reseñas.");
            }

            UpdateReviewCommand command = new UpdateReviewCommand(
                    reviewId,
                    resource.userId(),
                    resource.tourId(),
                    resource.rating()
            );

            var result = commandService.handle(command);

            return ResponseEntityAssembler
                    .toResponseEntityFromResult(
                            result,
                            ReviewResourceFromEntityAssembler::toResourceFromEntity,
                            HttpStatus.OK
                    );
        });
    }

    /**
     * Elimina una reseña y sus comentarios asociados.
     */
    @DeleteMapping("/{reviewId}")
    @Operation(summary = "Delete a review", description = "Only the authenticated tourist who owns the review can delete it.")
    public ResponseEntity<?> deleteReview(
            @PathVariable Long reviewId
    ) {

        return executeSafely(() -> {

            var actorId = actorResolver.resolveTouristId();
            if (actorId.isEmpty()) {
                return touristAccessDenied();
            }

            var review = queryService.handle(new GetReviewByIdQuery(reviewId));
            if (review.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            if (!actorId.get().equals(review.get().getUserId())) {
                return forbidden("Solo puedes gestionar tus propias reseñas.");
            }

            var result = commandService.handle(
                    new DeleteReviewCommand(reviewId)
            );

            if (result instanceof Result.Failure<Boolean, ApplicationError> failure) {
                return ProblemDetailFromApplicationErrorAssembler
                        .toResponseFromApplicationError(failure.error());
            }

            return ResponseEntity.noContent().build();
        });
    }

    /**
     * Distinguishes missing authentication from insufficient permissions.
     */
    private ResponseEntity<?> touristAccessDenied() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            var problem = ProblemDetail.forStatusAndDetail(
                    HttpStatus.UNAUTHORIZED,
                    "Debes iniciar sesión para gestionar reseñas."
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);
        }

        return forbidden("Solo los turistas autenticados pueden gestionar reseñas.");
    }

    private ResponseEntity<?> forbidden(String reason) {
        return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                ApplicationError.forbidden("Review", reason)
        );
    }

    /**
     * Convierte validaciones incorrectas en HTTP 400.
     */
    private ResponseEntity<?> executeSafely(
            Supplier<ResponseEntity<?>> operation
    ) {

        try {
            return operation.get();

        } catch (IllegalArgumentException exception) {

            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage()
            );

            return ResponseEntity.badRequest().body(problem);
        }
    }
}
