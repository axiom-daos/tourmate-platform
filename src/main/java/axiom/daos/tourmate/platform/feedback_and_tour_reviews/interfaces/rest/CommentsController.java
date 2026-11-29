package axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.application.commandservices.CommentCommandService;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.application.queryservices.CommentQueryService;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.application.queryservices.ReviewQueryService;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.commands.CreateCommentCommand;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.commands.UpdateCommentCommand;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.commands.DeleteCommentCommand;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.queries.GetAllCommentsQuery;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.queries.GetCommentByIdQuery;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.queries.GetCommentsByReviewIdQuery;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.queries.GetReviewByIdQuery;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.domain.model.entities.Comment;

import axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.resources.CreateCommentResource;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.resources.CommentResource;
import axiom.daos.tourmate.platform.feedback_and_tour_reviews.interfaces.rest.support.ReviewActorResolver;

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

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Controlador REST para gestionar comentarios.
 */
@RestController
@RequestMapping(
        value = "/api/v1/comments",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@Tag(
        name = "Comments",
        description = "Tour review comment management endpoints"
)
public class CommentsController {

    private final CommentCommandService commandService;
    private final CommentQueryService queryService;
    private final ReviewQueryService reviewQueryService;
    private final ReviewActorResolver actorResolver;

    public CommentsController(
            CommentCommandService commandService,
            CommentQueryService queryService,
            ReviewQueryService reviewQueryService,
            ReviewActorResolver actorResolver
    ) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.reviewQueryService = reviewQueryService;
        this.actorResolver = actorResolver;
    }

    /**
     * Obtiene todos los comentarios o filtra por reseña.
     */
    @GetMapping
    @Operation(summary = "Get all comments")
    public ResponseEntity<?> getComments(
            @RequestParam(required = false) Long reviewId
    ) {

        return executeSafely(() -> {

            var comments = reviewId == null
                    ? queryService.handle(new GetAllCommentsQuery())
                    : queryService.handle(
                    new GetCommentsByReviewIdQuery(reviewId)
            );

            var resources = comments.stream()
                    .map(CommentsController::toResource)
                    .toList();

            return ResponseEntity.ok(resources);
        });
    }

    /**
     * Busca un comentario por su identificador.
     */
    @GetMapping("/{commentId}")
    @Operation(summary = "Get comment by ID")
    public ResponseEntity<?> getCommentById(
            @PathVariable Long commentId
    ) {

        return executeSafely(() -> {

            var comment = queryService.handle(
                    new GetCommentByIdQuery(commentId)
            );

            if (comment.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(
                    toResource(comment.get())
            );
        });
    }

    /**
     * Crea un comentario para una reseña.
     */
    @PostMapping
    @Operation(summary = "Create a new comment", description = "Only the authenticated tourist who owns the review can create a comment.")
    public ResponseEntity<?> createComment(
            @RequestBody CreateCommentResource resource
    ) {

        return executeSafely(() -> {

            var actorId = actorResolver.resolveTouristId();
            if (actorId.isEmpty()) {
                return touristAccessDenied();
            }

            CreateCommentCommand command = new CreateCommentCommand(
                    resource.reviewId(),
                    resource.content()
            );

            var accessError = reviewAccessError(command.reviewId(), actorId.get());
            if (accessError.isPresent()) {
                return accessError.get();
            }

            var result = commandService.handle(command);

            return ResponseEntityAssembler
                    .toResponseEntityFromResult(
                            result,
                            CommentsController::toResource,
                            HttpStatus.CREATED
                    );
        });
    }

    /**
     * Actualiza solamente el contenido del comentario.
     */
    @PutMapping("/{commentId}")
    @Operation(summary = "Update a comment", description = "Only the owner of the original review can update its comment.")
    public ResponseEntity<?> updateComment(
            @PathVariable Long commentId,
            @RequestBody CreateCommentResource resource
    ) {

        return executeSafely(() -> {

            var actorId = actorResolver.resolveTouristId();
            if (actorId.isEmpty()) {
                return touristAccessDenied();
            }

            // Authorization uses the stored comment, not the reviewId in the request.
            var comment = queryService.handle(new GetCommentByIdQuery(commentId));
            if (comment.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            var accessError = reviewAccessError(comment.get().getReviewId(), actorId.get());
            if (accessError.isPresent()) {
                return accessError.get();
            }

            UpdateCommentCommand command = new UpdateCommentCommand(
                    commentId,
                    resource.reviewId(),
                    resource.content()
            );

            var result = commandService.handle(command);

            return ResponseEntityAssembler
                    .toResponseEntityFromResult(
                            result,
                            CommentsController::toResource,
                            HttpStatus.OK
                    );
        });
    }

    /**
     * Elimina un comentario existente.
     */
    @DeleteMapping("/{commentId}")
    @Operation(summary = "Delete a comment", description = "Only the owner of the original review can delete its comment.")
    public ResponseEntity<?> deleteComment(
            @PathVariable Long commentId
    ) {

        return executeSafely(() -> {

            var actorId = actorResolver.resolveTouristId();
            if (actorId.isEmpty()) {
                return touristAccessDenied();
            }

            var comment = queryService.handle(new GetCommentByIdQuery(commentId));
            if (comment.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            var accessError = reviewAccessError(comment.get().getReviewId(), actorId.get());
            if (accessError.isPresent()) {
                return accessError.get();
            }

            var result = commandService.handle(
                    new DeleteCommentCommand(commentId)
            );

            if (result instanceof Result.Failure<Boolean, ApplicationError> failure) {
                return ProblemDetailFromApplicationErrorAssembler
                        .toResponseFromApplicationError(failure.error());
            }

            return ResponseEntity.noContent().build();
        });
    }

    /**
     * Checks ownership of the review associated with a comment.
     */
    private Optional<ResponseEntity<?>> reviewAccessError(Long reviewId, Long actorId) {
        var review = reviewQueryService.handle(new GetReviewByIdQuery(reviewId));
        if (review.isEmpty()) {
            return Optional.of(ResponseEntity.notFound().build());
        }

        if (!actorId.equals(review.get().getUserId())) {
            return Optional.of(forbidden("Solo puedes gestionar comentarios de tus propias reseñas."));
        }

        return Optional.empty();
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
                    "Debes iniciar sesión para gestionar comentarios."
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);
        }

        return forbidden("Solo los turistas autenticados pueden gestionar comentarios.");
    }

    private ResponseEntity<?> forbidden(String reason) {
        return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                ApplicationError.forbidden("Comment", reason)
        );
    }

    /**
     * Convierte un comentario en un recurso REST.
     */
    private static CommentResource toResource(
            Comment comment
    ) {

        return new CommentResource(
                comment.getId(),
                comment.getReviewId(),
                comment.getContent(),
                comment.getCreatedAt()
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
