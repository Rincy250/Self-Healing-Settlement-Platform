package in.codekerdos.settlement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI settlementServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Settlement Service API")
                .description("Saga orchestrator for the Self-Healing Settlement Platform")
                .version("v1"));
    }
}
