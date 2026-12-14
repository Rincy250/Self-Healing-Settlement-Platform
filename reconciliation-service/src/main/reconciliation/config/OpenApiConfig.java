package in.codekerdos.reconciliation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI reconciliationServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Reconciliation Service API")
                .description("Scheduled sweep that independently re-detects drift the event pipeline missed")
                .version("v1"));
    }
}
