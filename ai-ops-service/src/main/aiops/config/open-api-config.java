package in.codekerdos.aiops.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI aiOpsServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("AI Ops Service API")
                .description("Autonomous operator: Groq tool-calling diagnoses signal-events incidents, auto-remediates or escalates")
                .version("v1"));
    }
}
