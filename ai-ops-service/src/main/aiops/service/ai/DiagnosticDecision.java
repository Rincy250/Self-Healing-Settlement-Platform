package in.codekerdos.aiops.service.ai;

/**
 * Forced-JSON structured output of the Groq diagnosis call
 * (ChatClient.call().entity(DiagnosisDecision.class)) — never free-text
 * parsed. "action" must be exactly one of the three below; AiOpsService
 * clamps anything else to ESCALATE, the safe default.
 */
public record DiagnosisDecision(String action, String rootCause, String summary) {

    public static final String ACTION_RETRY_SETTLEMENT = "RETRY_SETTLEMENT";
    public static final String ACTION_REROUTE_PAYOUT = "REROUTE_PAYOUT";
    public static final String ACTION_ESCALATE = "ESCALATE";
}
