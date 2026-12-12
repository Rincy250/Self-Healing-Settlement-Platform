package in.codekerdos.aiops.dto;

import in.codekerdos.aiops.entity.Incident;
import in.codekerdos.aiops.entity.IncidentAction;

import java.time.Instant;

public record IncidentResponse(
        Long id,
        Long settlementId,
        Long sourceIncidentId,
        String signalType,
        String signalDetails,
        IncidentAction action,
        String summary,
        String remediationResult,
        Instant createdAt
) {
    public static IncidentResponse from(Incident i) {
        return new IncidentResponse(i.getId(), i.getSettlementId(), i.getSourceIncidentId(), i.getSignalType(),
                i.getSignalDetails(), i.getAction(), i.getSummary(), i.getRemediationResult(), i.getCreatedAt());
    }
}
