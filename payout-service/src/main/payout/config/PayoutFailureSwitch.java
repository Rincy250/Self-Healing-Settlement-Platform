package in.codekerdos.payout.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The Week 6 Sunday classroom exercise: deliberately fail a mid-saga step
 * and watch compensation trigger. This flips between two failure sources —
 * the static app.payout.force-failure config value (set once at startup,
 * e.g. via docker-compose env var) and this runtime AtomicBoolean (flipped
 * live via POST /debug/force-failure without a restart, so an instructor
 * can demo the happy path first, then flip it on-stage).
 */
@Component
public class PayoutFailureSwitch {

    private final AtomicBoolean forced;

    public PayoutFailureSwitch(@Value("${app.payout.force-failure:false}") boolean initial) {
        this.forced = new AtomicBoolean(initial);
    }

    public boolean isForced() {
        return forced.get();
    }

    public boolean toggle() {
        return forced.updateAndGet(current -> !current);
    }

    public void set(boolean value) {
        forced.set(value);
    }
}
