package in.codekerdos.reconciliation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * One WebClient bean per upstream service, base-url'd from application.yml
 * so the same jar points at localhost in the h2 profile and at the compose
 * service names (settlement-service:8090 etc.) in the postgres profile.
 */
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient settlementWebClient(@Value("${app.services.settlement-base-url}") String baseUrl) {
        return WebClient.builder().baseUrl(baseUrl).build();
    }

    @Bean
    public WebClient ledgerWebClient(@Value("${app.services.ledger-base-url}") String baseUrl) {
        return WebClient.builder().baseUrl(baseUrl).build();
    }

    @Bean
    public WebClient payoutWebClient(@Value("${app.services.payout-base-url}") String baseUrl) {
        return WebClient.builder().baseUrl(baseUrl).build();
    }
}
