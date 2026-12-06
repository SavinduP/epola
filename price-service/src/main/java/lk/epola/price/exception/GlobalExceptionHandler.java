package lk.epola.price.exception;

import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns every exception into the common ePola error JSON ({@link ApiError}),
 * so the web app can show one kind of message whatever went wrong.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Every error our own code throws on purpose. */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> api(ApiException ex, HttpServletRequest req) {
        return error(ex.getStatus(), ex.getCode(), ex.getMessage(), ex.getFields(), req);
    }

    /** {@code @Valid} failed on a request body: one message per field. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> invalidBody(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fields.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Please check the highlighted fields", fields, req);
    }

    /** The body or a parameter could not be read: bad JSON, text where a number belongs, a missing value. */
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ApiError> unreadable(Exception ex, HttpServletRequest req) {
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED",
                "The request could not be read. Check the values and try again", null, req);
    }

    /** No X-User-Id header: the request did not come through the gateway with a token. */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiError> notSignedIn(MissingRequestHeaderException ex, HttpServletRequest req) {
        return error(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Please sign in to continue", null, req);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> noRoute(NoResourceFoundException ex, HttpServletRequest req) {
        return error(HttpStatus.NOT_FOUND, "NOT_FOUND", "There is nothing at " + req.getRequestURI(), null, req);
    }

    /** Two requests changed the same row at once ({@code @Version}): the later one loses. */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiError> changedAtOnce(OptimisticLockingFailureException ex, HttpServletRequest req) {
        return error(HttpStatus.CONFLICT, "CONFLICT", "Someone else changed this at the same moment. Please try again",
                null, req);
    }

    /** Another service could not be reached at all (down, or slower than the 2-second timeout). */
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiError> unreachable(FeignException ex, HttpServletRequest req) {
        log.warn("Call to another service failed on {}: {}", req.getRequestURI(), ex.getMessage());
        return error(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE",
                "A part of ePola we need is not available right now. Please try again in a moment", null, req);
    }

    /** Anything else is a bug: log it and give a polite 500. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception ex, HttpServletRequest req) {
        log.error("Unexpected error on {}", req.getRequestURI(), ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "Something went wrong on our side. Please try again", null, req);
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String code, String message,
                                                  Map<String, String> fields, HttpServletRequest req) {
        return ResponseEntity.status(status)
                .body(ApiError.of(status.value(), code, message, req.getRequestURI(), fields));
    }
}
