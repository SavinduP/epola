package lk.epola.user.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;

/**
 * The one exception we throw on purpose. Use the static methods, for example
 * throw ApiException.conflict("That email is already registered").
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String code;
    private final Map<String, String> fields;

    public ApiException(HttpStatus status, String code, String message, Map<String, String> fields) {
        super(message);
        this.status = status;
        this.code = code;
        this.fields = (fields == null) ? null : Map.copyOf(fields);
    }

    /** 400: a single field is invalid. */
    public static ApiException field(String name, String message) {
        return fields(Map.of(name, message));
    }

    /** 400: several fields are invalid (field name to message). */
    public static ApiException fields(Map<String, String> fields) {
        return new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED",
                "Please check the highlighted fields", fields);
    }

    /** 401: not signed in, or wrong credentials. */
    public static ApiException unauthorized(String message) {
        return new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", message, null);
    }

    /** 403: signed in, but not allowed to do this. */
    public static ApiException forbidden(String message) {
        return new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", message, null);
    }

    /** 404: the thing asked for does not exist. */
    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", message, null);
    }

    /** 409: clashes with existing data, such as a duplicate email. */
    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, "CONFLICT", message, null);
    }

    /** 422: the input is valid but breaks a business rule. */
    public static ApiException ruleBroken(String message) {
        return new ApiException(HttpStatus.UNPROCESSABLE_CONTENT, "RULE_BROKEN", message, null);
    }

    /** 503: a service we depend on is down or too slow. */
    public static ApiException unavailable(String message) {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", message, null);
    }

    public HttpStatus getStatus() { return status; }

    public String getCode() { return code; }

    public Map<String, String> getFields() { return fields; }
}