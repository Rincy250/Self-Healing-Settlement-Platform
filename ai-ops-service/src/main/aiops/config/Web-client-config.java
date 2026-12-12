package in.codekerdos.aiops.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/** One WebClient per upstream service — used both by the diagnostic tools and by the remediation calls. */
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

    @Bean
    public WebClient signalDispatcherWebClient(@Value("${app.services.signal-dispatcher-base-url}") String baseUrl) {
        return WebClient.builder().baseUrl(baseUrl).build();
    }
}
