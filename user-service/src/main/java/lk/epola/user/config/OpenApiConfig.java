package lk.epola.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/** Describes this service in Swagger UI: http://localhost:8081/swagger-ui/index.html */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI userServiceApi() {
        return new OpenAPI().info(new Info()
                .title("ePola user-service")
                .version("0.1.0")
                .description("Accounts, sign-up, sign-in and the signed-in user's own details"));
    }
}