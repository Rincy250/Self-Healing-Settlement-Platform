package in.codekerdos.aiops.service.ai;

/** Request shapes for the Spring AI function-calling beans in {@link AiFunctionConfig}. */
public final class ToolRequests {

    public record SettlementIdRequest(Long settlementId) {}

    public record EmptyRequest() {}

    private ToolRequests() {}
}
