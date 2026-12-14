package in.codekerdos.payout.controller;

import in.codekerdos.payout.dto.PayoutResponse;
import in.codekerdos.payout.service.PayoutService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** GET /payouts/{settlementId} is also the AI Ops tool "getPayoutStatus". */
@RestController
@RequestMapping("/payouts")
public class PayoutController {

    private final PayoutService payoutService;

    public PayoutController(PayoutService payoutService) {
        this.payoutService = payoutService;
    }

    @GetMapping("/{settlementId}")
    public PayoutResponse getBySettlementId(@PathVariable Long settlementId) {
        return PayoutResponse.from(payoutService.getBySettlementId(settlementId));
    }
}
