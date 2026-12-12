package in.codekerdos.aiops.service.ai;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

/**
 * Spring AI 1.0.0-M5 function-calling registration. The repo's task brief
 * describes the newer @Tool-annotated-class + ChatClient.tools(...) API, but
 * that only exists from Spring AI 1.0.0-M6 onward — the spring-ai-core
 * 1.0.0-M5 jar actually on the classpath here (pinned per CONVENTIONS.md)
 * only ships the older function-bean style: a Spring bean of type
 * java.util.function.Function annotated with @Description, referenced by
 * bean name via ChatClient.functions("beanName", ...) at call time (see
 * AiOpsService.diagnose). Each bean here just delegates to
 * AiOpsDiagnosticTools' WebClient calls.
 */
@Configuration
public class AiFunctionConfig {

    private final AiOpsDiagnosticTools tools;

    public AiFunctionConfig(AiOpsDiagnosticTools tools) {
        this.tools = tools;
    }

    @Bean
    @Description("Fetch a settlement's current state (status, amount, currency, retryCount) by its settlementId from settlement-service.")
    public Function<ToolRequests.SettlementIdRequest, String> getSettlementById() {
        return req -> tools.getSettlementById(req.settlementId());
    }

    @Bean
    @Description("Fetch all ledger entries for a settlementId from ledger-service — status is PENDING, POSTED, or REVERSED.")
    public Function<ToolRequests.SettlementIdRequest, String> getLedgerEntries() {
        return req -> tools.getLedgerEntries(req.settlementId());
    }

    @Bean
    @Description("Fetch the payout status for a settlementId from payout-service — status is PENDING, PROCESSING, COMPLETED, or FAILED.")
    public Function<ToolRequests.SettlementIdRequest, String> getPayoutStatus() {
        return req -> tools.getPayoutStatus(req.settlementId());
    }

    @Bean
    @Description("Fetch recent incidents raised by signal-dispatcher-service — useful to see if this settlement (or others) has a history of repeated signals. Takes no arguments.")
    public Function<ToolRequests.EmptyRequest, String> getRecentIncidents() {
        return req -> tools.getRecentIncidents();
    }
}
