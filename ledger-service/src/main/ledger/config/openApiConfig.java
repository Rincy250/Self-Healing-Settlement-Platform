package in.codekerdos.ledger.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ledgerServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Ledger Service API")
                .description("Posts and reverses ledger entries as a settlement saga participant")
                .version("v1"));
    }
}
