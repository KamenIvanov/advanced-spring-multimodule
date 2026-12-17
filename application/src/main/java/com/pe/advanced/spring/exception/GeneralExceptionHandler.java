package com.pe.advanced.spring.exception;

import com.pe.advanced.domain.exceptions.AuthenticationException;
import com.pe.advanced.domain.exceptions.AuthorizationException;
import com.pe.advanced.domain.exceptions.ConflictException;
import com.pe.advanced.domain.exceptions.NotFoundException;
import com.pe.advanced.domain.exceptions.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import tools.jackson.core.JacksonException;

import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestControllerAdvice
public class GeneralExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GeneralExceptionHandler.class);

    private static final String UNREADABLE_BODY = "Request body could not be read.";

    /**
     * A malformed path variable or request parameter is a bad request. The requester's
     * identification is no longer among them: it is a header read by the provider, which
     * reports its own failure as an authentication one.
     */
    @ExceptionHandler({MethodArgumentTypeMismatchException.class})
    public final ProblemDetail handleException(MethodArgumentTypeMismatchException e) {
        logger.warn("Malformed argument '{}': {}", e.getName(), e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Malformed value for '" + e.getName() + "'.");
    }

    /**
     * The request body could not be parsed at all - this fails before any domain object
     * exists to validate, which is why it is handled here rather than in the service layer.
     * <p>
     * A whole body refused for one bad value is the ordinary case in a batch, and "the body
     * could not be read" is a poor answer when the body held a hundred identifications. The
     * parser knows which one it was, so the response says so.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException e,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        logger.warn("Unreadable request body: {}", e.getMessage());

        final var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, describeUnreadable(e));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }

    /**
     * Where the parser gave up, named the way the caller wrote it.
     * <p>
     * The path is built from the parser's own references rather than from its message, because
     * the message is written in Java: it names the types it was constructing, and those are not
     * the caller's business. A reference is either a property or a position in a collection, so
     * what comes out of this is the shape the caller sent, as in {@code productIds[42]}.
     */
    private static String describeUnreadable(HttpMessageNotReadableException e) {
        if (!(e.getCause() instanceof JacksonException cause)) {
            return UNREADABLE_BODY;
        }

        final var path = new StringBuilder();
        for (final var reference : cause.getPath()) {
            if (reference.getPropertyName() != null) {
                if (!path.isEmpty()) {
                    path.append('.');
                }
                path.append(reference.getPropertyName());
            } else if (reference.getIndex() >= 0) {
                path.append('[').append(reference.getIndex()).append(']');
            }
        }

        return path.isEmpty() ? UNREADABLE_BODY : "'" + path + "' could not be read.";
    }

    @ExceptionHandler({ DataIntegrityViolationException.class })
    public final ProblemDetail handleException(DataIntegrityViolationException e) {
        logger.warn("Integrity constraint violated: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "The request conflicts with existing data.");
    }

    /**
     * A body that broke the constraints the contract declares. The fields are named, because a
     * client developer reading "validation failed" has to guess, and the generated specification
     * already tells them which fields are required - this says which ones they missed.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        final var violations = describe(e.getBindingResult());

        logger.warn("Rejected body: {}", violations);

        final var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, violations);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }

    /**
     * The same constraints, broken in a query string rather than in a body.
     * <p>
     * A parameter object bound with {@code @ModelAttribute} fails as a {@link BindException},
     * which the base class does not handle at all, so without this method a page below the first
     * one would reach the catch-all below and answer 500 for what is plainly a bad request. The
     * exception above is a subclass of this one, and a handler declared for the exact type wins
     * over a handler declared for its parent, so bodies keep their own method and everything else
     * that binds and validates arrives here.
     */
    @ExceptionHandler({BindException.class})
    public final ProblemDetail handleException(BindException e) {
        final var violations = describe(e.getBindingResult());
        logger.warn("Rejected request arguments: {}", violations);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, violations);
    }

    /**
     * Every violation in one sentence, the field ones named and the rest not.
     * <p>
     * A constraint declared on a class rather than on a field has no field to name - it is a rule
     * about the relationship between two of them - and arrives as a global error. Reading only
     * the field errors, which is what this handler did until a class-level constraint existed,
     * answers such a violation with 400 and an empty detail.
     */
    private static String describe(FieldError error) {
        if (!error.isBindingFailure()) {
            return "'" + error.getField() + "' " + error.getDefaultMessage();
        }

        // A value that could not be converted at all fails before any constraint is consulted,
        // and Spring's own message for it describes the failure to whoever wrote the server: two
        // Java type names, the property repeated three times, and the annotations that happen to
        // sit on the target type. None of that is the caller's business, and the caller is the
        // one reading this.
        return "'" + error.getField() + "' cannot be read from '" + error.getRejectedValue() + "'";
    }

    private static String describe(BindingResult result) {
        final var fields = result.getFieldErrors().stream()
                .map(GeneralExceptionHandler::describe);

        final var globals = result.getGlobalErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage);

        return Stream.concat(fields, globals)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    @ExceptionHandler({ValidationException.class})
    public final ProblemDetail handleException(ValidationException e) {
        logger.warn("Rejected request: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /**
     * Hibernate's own optimistic locking, as opposed to the precondition the DAO checks against
     * what the caller read. This one means two writes raced inside the same moment, which is rare
     * and which the caller resolves the same way: read again and retry.
     */
    @ExceptionHandler({ObjectOptimisticLockingFailureException.class})
    public final ProblemDetail handleException(ObjectOptimisticLockingFailureException e) {
        logger.warn("Lost optimistic locking race: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "The entity was changed by somebody else since it was read. Read it again and retry.");
    }

    @ExceptionHandler({AuthenticationException.class})
    public final ProblemDetail handleException(AuthenticationException e) {
        logger.warn("Unauthenticated request: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler({AuthorizationException.class})
    public final ProblemDetail handleException(AuthorizationException e) {
        logger.warn("Authorization failed: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler({NotFoundException.class})
    public final ProblemDetail handleException(NotFoundException e) {
        logger.warn("Entity not found: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({IllegalStateException.class})
    public final ProblemDetail handleException(IllegalStateException e) {
        logger.warn("Invalid state transition: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({ConflictException.class})
    public final ProblemDetail handleException(ConflictException e) {
        logger.warn("Conflict: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({Throwable.class})
    public final ProblemDetail handleException(Throwable e) {
        logger.error("Unhandled exception", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
    }
}