package lk.epola.user.client;

import java.io.InputStream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import feign.Response;
import feign.codec.ErrorDecoder;
import lk.epola.user.exception.ApiError;
import lk.epola.user.exception.ApiException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Turns an error answer from another service back into our own ApiException.
 * Feign calls decode() whenever the other service replies with an error status.
 */
@Component
public class RemoteErrorDecoder implements ErrorDecoder {

    private final JsonMapper json = JsonMapper.builder().build();

    @Override
    public Exception decode(String methodKey, Response response) {
        ApiError remote = readBody(response);
        HttpStatus status = HttpStatus.resolve(response.status());

        // A 4xx means our request was wrong: pass the other service's message on.
        if (remote != null && status != null && status.is4xxClientError()) {
            return new ApiException(status, remote.error(), remote.message(), remote.fields());
        }
        // A 5xx, or an answer we cannot read: treat the other service as unavailable.
        return ApiException.unavailable("A service we need is not responding. Please try again");
    }

    private ApiError readBody(Response response) {
        if (response.body() == null) {
            return null;
        }
        try (InputStream in = response.body().asInputStream()) {
            return json.readValue(in, ApiError.class);
        } catch (Exception e) {
            return null;
        }
    }
}