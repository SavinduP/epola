package lk.epola.price.exception;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/** Standard error JSON shape returned across ePola services. */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fields
) {

    public static ApiError of(int status, String error, String message, String path, Map<String, String> fields) {
        return new ApiError(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), status, error, message, path, fields);
    }
}
