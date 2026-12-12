package in.codekerdos.aiops.service.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * The callable "tools" Groq can invoke during diagnosis. Each is a thin
 * WebClient call against the SAME read endpoints the other services already
 * expose for humans/Swagger — no new read APIs were added. Wired up as
 * Spring AI function-calling beans in {@link AiFunctionConfig} (Spring AI
 * 1.0.0-M5's actual function-calling surface — see that class's javadoc for
 * why: the @Tool annotation / ChatClient.tools(...) mentioned in some
 * write-ups is a 1.0.0-M6+ API that does not exist in the M5 jar this repo
 * pins, per CONVENTIONS.md).
 */
@Component
public class AiOpsDiagnosticTools {

    private static final Logger log = LoggerFactory.getLogger(AiOpsDiagnosticTools.class);

    private final WebClient settlementWebClient;
    private final WebClient ledgerWebClient;
    private final WebClient payoutWebClient;
    private final WebClient signalDispatcherWebClient;

    public AiOpsDiagnosticTools(WebClient settlementWebClient, WebClient ledgerWebClient,
                                 WebClient payoutWebClient, WebClient signalDispatcherWebClient) {
        this.settlementWebClient = settlementWebClient;
        this.ledgerWebClient = ledgerWebClient;
        this.payoutWebClient = payoutWebClient;
        this.signalDispatcherWebClient = signalDispatcherWebClient;
    }

    public String getSettlementById(Long settlementId) {
        return get(settlementWebClient, "/settlements/" + settlementId, "settlement " + settlementId);
    }

    public String getLedgerEntries(Long settlementId) {
        return get(ledgerWebClient, "/ledger-entries?settlementId=" + settlementId, "ledger entries for settlement " + settlementId);
    }

    public String getPayoutStatus(Long settlementId) {
        return get(payoutWebClient, "/payouts/" + settlementId, "payout for settlement " + settlementId);
    }

    public String getRecentIncidents() {
        return get(signalDispatcherWebClient, "/incidents", "recent incidents");
    }

    private String get(WebClient client, String uri, String label) {
        try {
            String body = client.get().uri(uri).retrieve().bodyToMono(String.class).block();
            return body != null ? body : "No data returned for " + label;
        } catch (WebClientResponseException.NotFound e) {
            return "Not found: " + label;
        } catch (Exception e) {
            log.warn("Tool call failed fetching {}: {}", label, e.getMessage());
            return "Error fetching " + label + ": " + e.getMessage();
        }
    }
}
