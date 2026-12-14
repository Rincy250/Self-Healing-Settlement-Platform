package in.codekerdos.payout.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI payoutServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Payout Service API")
                .description("Simulates payouts to an external rail; the compensation-triggering saga step")
                .version("v1"));
    }
}
