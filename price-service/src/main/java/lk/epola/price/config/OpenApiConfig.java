package lk.epola.price.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configures Swagger UI metadata and hides gateway-injected {@link CurrentUser} parameters. */
@Configuration
public class OpenApiConfig {

    static {
        SpringDocUtils.getConfig().addRequestWrapperToIgnore(CurrentUser.class);
    }

    @Bean
    public OpenAPI epolaOpenApi(@Value("${spring.application.name}") String name) {
        return new OpenAPI().info(new Info()
                .title("ePola " + name)
                .version("0.1.0")
                .description("Part of ePola, smart buying at the Dambulla Economic Centre. "
                        + "Call /api paths through the gateway on :8080; /internal paths are for other services only."));
    }
}
