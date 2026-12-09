package lk.epola.user.config;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import lk.epola.user.exception.ApiException;

/** Fills any controller parameter of type CurrentUser from the gateway's headers. */
public class CurrentUserResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return CurrentUser.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest request, WebDataBinderFactory binderFactory) {
        String id = request.getHeader("X-User-Id");
        String role = request.getHeader("X-User-Role");
        if (id == null || role == null) {
            throw ApiException.unauthorized("Please sign in to continue");
        }
        try {
            // The gateway URL-encodes the name so non-ASCII letters survive in a header.
            String name = request.getHeader("X-User-Name");
            String decoded = (name == null) ? "" : URLDecoder.decode(name, StandardCharsets.UTF_8);
            return new CurrentUser(Long.valueOf(id), role, decoded);
        } catch (NumberFormatException e) {
            throw ApiException.unauthorized("Please sign in to continue");
        }
    }
}