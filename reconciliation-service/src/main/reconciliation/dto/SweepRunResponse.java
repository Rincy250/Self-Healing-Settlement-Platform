package in.codekerdos.reconciliation.dto;

import in.codekerdos.reconciliation.entity.SweepRun;

import java.time.Instant;

public record SweepRunResponse(
        Long id,
        Instant startedAt,
        Instant finishedAt,
        int settlementsChecked,
        int driftFound,
        String details
) {
    public static SweepRunResponse from(SweepRun s) {
        return new SweepRunResponse(s.getId(), s.getStartedAt(), s.getFinishedAt(),
                s.getSettlementsChecked(), s.getDriftFound(), s.getDetails());
    }
}
