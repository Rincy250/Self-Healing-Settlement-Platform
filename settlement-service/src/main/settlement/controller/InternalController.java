package in.codekerdos.settlement.controller;

import in.codekerdos.settlement.dto.SettlementResponse;
import in.codekerdos.settlement.service.SettlementService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Internal, service-to-service-only surface — called by ai-ops-service's
 * auto-remediation step when it decides a stuck settlement just needs to be
 * re-kicked through the saga rather than escalated to a human.
 * (No auth on this endpoint by design for the classroom demo — see
 * week-06-settlement-service/README.md for the production note.)
 */
@RestController
@RequestMapping("/internal")
public class InternalController {

    private final SettlementService settlementService;

    public InternalController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping("/retry/{settlementId}")
    public SettlementResponse retry(@PathVariable Long settlementId) {
        return SettlementResponse.from(settlementService.retry(settlementId));
    }
}
