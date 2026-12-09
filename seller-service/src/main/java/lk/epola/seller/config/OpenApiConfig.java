package lk.epola.seller.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Title and description shown in this service's Swagger UI (/swagger-ui.html). */
@Configuration
public class OpenApiConfig {

    static {
        // CurrentUser comes from gateway headers, not from the request: hide it in Swagger.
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