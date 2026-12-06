package lk.epola.price.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * The one exception for every error ePola throws on purpose. It carries the HTTP
 * status and error code that {@link GlobalExceptionHandler} puts into the common
 * error JSON. Create it with the static methods, for example
 * {@code throw ApiException.notFound("Listing 5 was not found");}
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String code;
    private final Map<String, String> fields;

    public ApiException(HttpStatus status, String code, String message, Map<String, String> fields) {
        super(message);
        this.status = status;
        this.code = code;
        this.fields = fields == null ? null : Map.copyOf(fields);
    }

    /** 400: one field is wrong. The web app shows the message under that field. */
    public static ApiException field(String field, String message) {
        return fields(Map.of(field, message));
    }

    /** 400: several fields are wrong (field name → message). */
    public static ApiException fields(Map<String, String> fields) {
        return new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Please check the highlighted fields",
                fields);
    }

    /** 401: not signed in, or wrong sign-in details. */
    public static ApiException unauthorized(String message) {
        return new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", message, null);
    }

    /** 403: wrong role, or not the caller's own data. */
    public static ApiException forbidden(String message) {
        return new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", message, null);
    }

    /** 404: the id does not exist. */
    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", message, null);
    }

    /** 409: someone else changed the same data first. */
    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, "CONFLICT", message, null);
    }

    /** 422: valid input that breaks a business rule, e.g. a second listing for the same produce today. */
    public static ApiException ruleBroken(String message) {
        return new ApiException(HttpStatus.UNPROCESSABLE_CONTENT, "RULE_BROKEN", message, null);
    }

    /** 503: a service we need is down or too slow. */
    public static ApiException unavailable(String message) {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", message, null);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    /** Field name → message, only for 400 VALIDATION_FAILED; otherwise null. */
    public Map<String, String> getFields() {
        return fields;
    }
}
