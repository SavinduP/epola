package lk.epola.price.client;

import feign.Response;
import feign.codec.ErrorDecoder;
import lk.epola.price.exception.ApiError;
import lk.epola.price.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;

/** Decodes downstream ePola Feign errors into {@link ApiException}. */
@Component
public class RemoteErrorDecoder implements ErrorDecoder {

    private final JsonMapper json = JsonMapper.builder().build();

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.status() < 500 && response.body() != null) {
            try (InputStream body = response.body().asInputStream()) {
                ApiError error = json.readValue(body, ApiError.class);
                return new ApiException(
                        HttpStatus.valueOf(response.status()),
                        error.error(),
                        error.message(),
                        error.fields()
                );
            } catch (Exception e) {
                // Fall back to 503 when the body is not in ApiError format.
            }
        }
        return ApiException.unavailable(
                "A part of ePola we need is not available right now. Please try again in a moment");
    }
}
