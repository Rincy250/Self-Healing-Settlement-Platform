package in.codekerdos.aiops.service;

import in.codekerdos.aiops.entity.Incident;
import in.codekerdos.aiops.entity.IncidentAction;
import in.codekerdos.aiops.event.SignalEvent;
import in.codekerdos.aiops.repository.IncidentRepository;
import in.codekerdos.aiops.service.ai.DiagnosisDecision;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * The autonomous operator loop:
 *   1. A signal-events message lands (SignalListener).
 *   2. Groq, given the signal plus 4 callable functions (getSettlementById,
 *      getLedgerEntries, getPayoutStatus, getRecentIncidents — Spring AI
 *      1.0.0-M5 function-calling beans registered in AiFunctionConfig, see
 *      its javadoc), decides a root cause and one of three actions, returned
 *      as forced-JSON (DiagnosisDecision) — never free-text parsed.
 *   3. RETRY_SETTLEMENT / REROUTE_PAYOUT -> AI Ops itself calls the
 *      relevant service's /internal/* endpoint (auto-remediation).
 *      ESCALATE -> no remediation call, just a persisted, human-readable
 *      Incident row exposed via GET /incidents/{id}.
 * The whole Groq round-trip is wrapped in CircuitBreaker+Retry+Bulkhead; if
 * Groq is unavailable, diagnosis degrades to a safe ESCALATE with a fixed
 * summary instead of hanging or crashing the Kafka listener thread.
 */
@Service
public class AiOpsService {

    private static final Logger log = LoggerFactory.getLogger(AiOpsService.class);

    /** Bean names of the @Description-annotated Function beans in AiFunctionConfig. */
    private static final String[] DIAGNOSTIC_FUNCTIONS = {
            "getSettlementById", "getLedgerEntries", "getPayoutStatus", "getRecentIncidents"
    };

    private final ChatClient chatClient;
    private final IncidentRepository incidentRepository;
    private final WebClient settlementWebClient;
    private final WebClient payoutWebClient;

    public AiOpsService(ChatClient chatClient, IncidentRepository incidentRepository,
                         WebClient settlementWebClient, WebClient payoutWebClient) {
        this.chatClient = chatClient;
        this.incidentRepository = incidentRepository;
        this.settlementWebClient = settlementWebClient;
        this.payoutWebClient = payoutWebClient;
    }

    public void handleSignal(SignalEvent event) {
        DiagnosisDecision decision = diagnose(event);
        applyDecision(event, decision);
    }

    @CircuitBreaker(name = "groqDiagnosis", fallbackMethod = "fallbackDiagnosis")
    @Retry(name = "groqDiagnosis")
    @Bulkhead(name = "groqDiagnosis")
    DiagnosisDecision diagnose(SignalEvent event) {
        String prompt = buildPrompt(event);
        DiagnosisDecision decision = chatClient.prompt()
                .system("""
                        You are an autonomous Site Reliability Operator for a settlement platform.
                        You will be given one anomaly signal about a settlement. Use the available
                        tools (getSettlementById, getLedgerEntries, getPayoutStatus,
                        getRecentIncidents) to investigate the settlement's actual current state
                        before deciding.

                        Decide exactly one action:
                        - "RETRY_SETTLEMENT": the settlement looks stuck PENDING but the underlying
                          ledger/payout data suggests a transient delivery problem (e.g. an outbox
                          event or Kafka message was likely dropped) — safe to re-kick the saga.
                        - "REROUTE_PAYOUT": the payout specifically is FAILED and the settlement/
                          ledger otherwise look healthy — safe to retry the payout on a backup rail.
                        - "ESCALATE": anything else, including a genuine amount mismatch, a
                          settlement already in a terminal state, or any signal you are not
                          confident is safe to auto-fix. When in doubt, escalate.

                        Respond with ONLY a JSON object matching this exact shape, no extra text:
                        {"action": "RETRY_SETTLEMENT|REROUTE_PAYOUT|ESCALATE", "rootCause": "<1-2 sentence root cause>", "summary": "<2-4 sentence human-readable incident summary>"}
                        """)
                .user(prompt)
                .functions(DIAGNOSTIC_FUNCTIONS)
                .call()
                .entity(DiagnosisDecision.class);
        return validate(decision);
    }

    DiagnosisDecision fallbackDiagnosis(SignalEvent event, Throwable t) {
        log.warn("Groq diagnosis failed for settlement {} — escalating with a safe default. Cause: {}",
                event.getSettlementId(), t.toString());
        return new DiagnosisDecision(DiagnosisDecision.ACTION_ESCALATE,
                "AI diagnosis unavailable (circuit breaker open / Groq call failing).",
                "Escalated without AI diagnosis: " + event.getType() + " signal for settlement "
                        + event.getSettlementId() + " — " + event.getDetails());
    }

    DiagnosisDecision validate(DiagnosisDecision decision) {
        if (decision == null || decision.action() == null) {
            return new DiagnosisDecision(DiagnosisDecision.ACTION_ESCALATE,
                    "Model returned an empty response.", "Escalated — AI returned no diagnosis.");
        }
        return switch (decision.action()) {
            case DiagnosisDecision.ACTION_RETRY_SETTLEMENT, DiagnosisDecision.ACTION_REROUTE_PAYOUT,
                 DiagnosisDecision.ACTION_ESCALATE -> decision;
            default -> new DiagnosisDecision(DiagnosisDecision.ACTION_ESCALATE,
                    decision.rootCause(), "Escalated — invalid action '" + decision.action() + "' clamped to ESCALATE. " + decision.summary());
        };
    }

    private void applyDecision(SignalEvent event, DiagnosisDecision decision) {
        Incident incident = new Incident();
        incident.setSettlementId(event.getSettlementId());
        incident.setSourceIncidentId(event.getIncidentId());
        incident.setSignalType(event.getType());
        incident.setSignalDetails(event.getDetails());
        incident.setSummary(decision.summary());

        String remediationResult;
        IncidentAction action;
        switch (decision.action()) {
            case DiagnosisDecision.ACTION_RETRY_SETTLEMENT -> {
                action = IncidentAction.AUTO_REMEDIATED;
                remediationResult = callRemediation(() -> settlementWebClient.post()
                        .uri("/internal/retry/{settlementId}", event.getSettlementId())
                        .retrieve().bodyToMono(String.class).block(), "retry settlement");
            }
            case DiagnosisDecision.ACTION_REROUTE_PAYOUT -> {
                action = IncidentAction.AUTO_REMEDIATED;
                remediationResult = callRemediation(() -> payoutWebClient.post()
                        .uri("/internal/reroute/{settlementId}", event.getSettlementId())
                        .retrieve().bodyToMono(String.class).block(), "reroute payout");
            }
            default -> {
                action = IncidentAction.ESCALATED;
                remediationResult = "No auto-remediation attempted — escalated for human review.";
            }
        }
        incident.setAction(action);
        incident.setRemediationResult(remediationResult);
        incident = incidentRepository.save(incident);

        log.info("AI Ops diagnosis for settlement {}: action={} incidentId={} — {}",
                event.getSettlementId(), decision.action(), incident.getId(), decision.rootCause());
    }

    private String callRemediation(java.util.function.Supplier<String> call, String label) {
        try {
            call.get();
            return "Auto-remediation succeeded: " + label;
        } catch (Exception e) {
            log.warn("Auto-remediation '{}' failed for a settlement: {}", label, e.getMessage());
            return "Auto-remediation FAILED (" + label + "): " + e.getMessage();
        }
    }

    private String buildPrompt(SignalEvent event) {
        return """
                Anomaly signal received:
                - type: %s
                - settlementId: %s
                - details: %s
                - source: %s
                - timestamp: %s

                Investigate using the available tools, then decide the action.
                """.formatted(event.getType(), event.getSettlementId(), event.getDetails(),
                event.getSource(), event.getTimestamp());
    }
}
