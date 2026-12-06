package lk.epola.price.client;

import feign.Response;
import feign.codec.ErrorDecoder;
import lk.epola.price.exception.ApiError;
import lk.epola.price.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;

/**
 * Used by every Feign client in this service. When another ePola service answers
 * with an error, this rethrows it here with the same status and message, so the
 * user sees the other service's message (for example "Stall B-12 already belongs
 * to another seller"). A 5xx answer, or one that is not ePola's error JSON, becomes 503.
 * Timeouts (2 s) are in application.yml.
 */
@Component
public class RemoteErrorDecoder implements ErrorDecoder {

    private final JsonMapper json = JsonMapper.builder().build();

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.status() < 500 && response.body() != null) {
            try (InputStream body = response.body().asInputStream()) {
                ApiError error = json.readValue(body, ApiError.class);
                return new ApiException(HttpStatus.valueOf(response.status()), error.error(), error.message(),
                        error.fields());
            } catch (Exception e) {
                // Not our error JSON: treat it like the service being down.
            }
        }
        return ApiException.unavailable("A part of ePola we need is not available right now. Please try again in a moment");
    }
}
