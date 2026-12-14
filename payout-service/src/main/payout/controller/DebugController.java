package in.codekerdos.payout.controller;

import in.codekerdos.payout.config.PayoutFailureSwitch;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * The Week 6 Sunday "force a failure" exercise lives here — flip this on,
 * create a settlement, watch PAYOUT_FAILED trigger the compensation saga.
 */
@RestController
@RequestMapping("/debug")
public class DebugController {

    private final PayoutFailureSwitch failureSwitch;

    public DebugController(PayoutFailureSwitch failureSwitch) {
        this.failureSwitch = failureSwitch;
    }

    @GetMapping("/force-failure")
    public Map<String, Boolean> status() {
        return Map.of("forceFailure", failureSwitch.isForced());
    }

    @PostMapping("/force-failure")
    public Map<String, Boolean> toggle() {
        return Map.of("forceFailure", failureSwitch.toggle());
    }
}
