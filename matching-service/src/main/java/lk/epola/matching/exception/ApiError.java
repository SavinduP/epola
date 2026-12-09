package lk.epola.matching.exception;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/**
 * The one error format every ePola service returns.
 *
 * @param timestamp when the error happened
 * @param status    HTTP status code
 * @param error     machine-readable code, e.g. {@code NOT_FOUND}
 * @param message   message written for the user
 * @param path      request path
 * @param fields    field → message, only for {@code VALIDATION_FAILED}
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiError(LocalDateTime timestamp, int status, String error, String message, String path,
                       Map<String, String> fields) {

    public static ApiError of(int status, String error, String message, String path, Map<String, String> fields) {
        return new ApiError(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), status, error, message, path, fields);
    }
}
