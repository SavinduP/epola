package lk.epola.matching.config;

import lk.epola.matching.exception.ApiException;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** Builds a {@link CurrentUser} from the gateway's headers for any controller parameter of that type. */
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
        if (id == null || id.isBlank() || role == null) {
            throw ApiException.unauthorized("Please sign in to continue");
        }
        try {
            String name = request.getHeader("X-User-Name");
            return new CurrentUser(Long.valueOf(id), role,
                    name == null ? "" : URLDecoder.decode(name, StandardCharsets.UTF_8));
        } catch (NumberFormatException e) {
            throw ApiException.unauthorized("Please sign in to continue");
        }
    }
}
