package in.codekerdos.payout.controller;

import in.codekerdos.payout.dto.PayoutResponse;
import in.codekerdos.payout.service.PayoutService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Internal, service-to-service-only surface — called by AI Ops auto-remediation. */
@RestController
@RequestMapping("/internal")
public class InternalController {

    private final PayoutService payoutService;

    public InternalController(PayoutService payoutService) {
        this.payoutService = payoutService;
    }

    @PostMapping("/reroute/{settlementId}")
    public PayoutResponse reroute(@PathVariable Long settlementId) {
        return PayoutResponse.from(payoutService.reroute(settlementId));
    }
}
