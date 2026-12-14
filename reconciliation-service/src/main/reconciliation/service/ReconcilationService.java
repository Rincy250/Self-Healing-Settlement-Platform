package in.codekerdos.reconciliation.service;

import in.codekerdos.reconciliation.dto.LedgerEntryView;
import in.codekerdos.reconciliation.dto.PayoutView;
import in.codekerdos.reconciliation.dto.SettlementView;
import in.codekerdos.reconciliation.entity.SweepRun;
import in.codekerdos.reconciliation.event.KafkaTopics;
import in.codekerdos.reconciliation.event.SignalEvent;
import in.codekerdos.reconciliation.repository.SweepRunRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Independent, redundant safety net alongside signal-dispatcher-service:
 * instead of reacting to CDC/Kafka events, this sweep calls the real
 * settlement/ledger/payout REST read endpoints directly over WebClient on a
 * timer and re-derives whether each settlement's state is internally
 * consistent. This catches drift the event pipeline missed entirely — e.g.
 * a Kafka message that was silently dropped, or a Debezium connector that
 * was down for a window — because it never depends on any event actually
 * having been delivered.
 * <p>
 * {@link #detectDrift} is deliberately a pure, side-effect-free function of
 * three DTOs so it can be unit tested without a WebClient or a running
 * broker.
 */
@Service
public class ReconciliationService {

    private static final Logger log = LoggerFactory.getLogger(ReconciliationService.class);

    private final WebClient settlementWebClient;
    private final WebClient ledgerWebClient;
    private final WebClient payoutWebClient;
    private final SweepRunRepository sweepRunRepository;
    private final KafkaTemplate<String, SignalEvent> kafkaTemplate;
    private final long stalePendingThresholdSeconds;
    private final boolean kafkaEnabled;

    public ReconciliationService(WebClient settlementWebClient, WebClient ledgerWebClient, WebClient payoutWebClient,
                                  SweepRunRepository sweepRunRepository, KafkaTemplate<String, SignalEvent> kafkaTemplate,
                                  @Value("${app.reconciliation.stale-pending-threshold-seconds:120}") long stalePendingThresholdSeconds,
                                  @Value("${app.kafka.enabled:true}") boolean kafkaEnabled) {
        this.settlementWebClient = settlementWebClient;
        this.ledgerWebClient = ledgerWebClient;
        this.payoutWebClient = payoutWebClient;
        this.sweepRunRepository = sweepRunRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.stalePendingThresholdSeconds = stalePendingThresholdSeconds;
        this.kafkaEnabled = kafkaEnabled;
    }

    @Scheduled(fixedDelayString = "${app.reconciliation.sweep-interval-ms:60000}")
    public void sweep() {
        SweepRun run = new SweepRun();
        run.setStartedAt(Instant.now());
        List<String> driftDetails = new ArrayList<>();
        int checked = 0;

        try {
            List<SettlementView> settlements = settlementWebClient.get()
                    .uri("/settlements")
                    .retrieve()
                    .bodyToFlux(SettlementView.class)
                    .collectList()
                    .block();

            if (settlements != null) {
                for (SettlementView settlement : settlements) {
                    checked++;
                    LedgerEntryView ledger = fetchLedgerEntry(settlement.id());
                    PayoutView payout = fetchPayout(settlement.id());

                    List<String> drift = detectDrift(settlement, ledger, payout);
                    for (String reason : drift) {
                        driftDetails.add("settlement " + settlement.id() + ": " + reason);
                        publishDriftSignal(settlement.id(), reason);
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Reconciliation sweep failed: {}", ex.getMessage(), ex);
            driftDetails.add("sweep error: " + ex.getMessage());
        }

        run.setSettlementsChecked(checked);
        run.setDriftFound(driftDetails.size());
        run.setDetails(driftDetails.isEmpty() ? "No drift detected" : String.join(" | ", driftDetails));
        run.setFinishedAt(Instant.now());
        sweepRunRepository.save(run);

        if (driftDetails.isEmpty()) {
            log.info("Reconciliation sweep complete: checked {} settlements, no drift", checked);
        } else {
            log.warn("Reconciliation sweep complete: checked {} settlements, found {} drift issue(s)", checked, driftDetails.size());
        }
    }

    /**
     * Pure drift-detection logic — independently re-derives whether a
     * settlement's state is consistent with its ledger entry and payout,
     * the same kind of checks a human running a manual audit would do.
     * ledger/payout may be null (not found on the remote service, e.g. 404)
     * which is itself potentially drift once the settlement is old enough
     * to expect one.
     */
    List<String> detectDrift(SettlementView settlement, LedgerEntryView ledger, PayoutView payout) {
        List<String> issues = new ArrayList<>();
        boolean stale = settlement.updatedAt() != null
                && settlement.updatedAt().isBefore(Instant.now().minus(stalePendingThresholdSeconds, ChronoUnit.SECONDS));

        switch (settlement.status()) {
            case "PENDING" -> {
                if (stale && ledger != null && "POSTED".equals(ledger.status())
                        && payout != null && "COMPLETED".equals(payout.status())) {
                    issues.add("stuck PENDING but ledger POSTED and payout COMPLETED — settlement-service missed the terminal payout-events(PAYOUT_COMPLETED) event");
                } else if (stale && ledger == null) {
                    issues.add("stuck PENDING for over " + stalePendingThresholdSeconds + "s with no ledger entry at all — SETTLEMENT_INITIATED likely never reached ledger-service");
                }
            }
            case "COMPLETED" -> {
                if (ledger == null) {
                    issues.add("COMPLETED but no ledger entry exists");
                } else if (!"POSTED".equals(ledger.status())) {
                    issues.add("COMPLETED but ledger entry status is " + ledger.status() + " (expected POSTED)");
                }
                if (payout == null) {
                    issues.add("COMPLETED but no payout exists");
                } else if (!"COMPLETED".equals(payout.status())) {
                    issues.add("COMPLETED but payout status is " + payout.status() + " (expected COMPLETED)");
                }
            }
            case "FAILED_COMPENSATED" -> {
                if (ledger != null && !"REVERSED".equals(ledger.status())) {
                    issues.add("FAILED_COMPENSATED but ledger entry status is " + ledger.status() + " (expected REVERSED) — compensation did not actually land");
                }
            }
            default -> { /* unknown status — nothing to check */ }
        }

        if (ledger != null && ledger.amount() != null && settlement.amount() != null
                && settlement.amount().compareTo(ledger.amount()) != 0) {
            issues.add(amountMismatch(settlement.amount(), ledger.amount()));
        }

        return issues;
    }

    private static String amountMismatch(BigDecimal settlementAmount, BigDecimal ledgerAmount) {
        return "amount mismatch: settlement=" + settlementAmount + " ledger=" + ledgerAmount;
    }

    private LedgerEntryView fetchLedgerEntry(Long settlementId) {
        try {
            List<LedgerEntryView> entries = ledgerWebClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/ledger-entries").queryParam("settlementId", settlementId).build())
                    .retrieve()
                    .bodyToFlux(LedgerEntryView.class)
                    .collectList()
                    .block();
            return (entries == null || entries.isEmpty()) ? null : entries.get(0);
        } catch (WebClientResponseException.NotFound e) {
            return null;
        } catch (Exception e) {
            log.warn("Could not fetch ledger entry for settlement {}: {}", settlementId, e.getMessage());
            return null;
        }
    }

    private PayoutView fetchPayout(Long settlementId) {
        try {
            return payoutWebClient.get()
                    .uri("/payouts/{settlementId}", settlementId)
                    .retrieve()
                    .bodyToMono(PayoutView.class)
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            return null;
        } catch (Exception e) {
            log.warn("Could not fetch payout for settlement {}: {}", settlementId, e.getMessage());
            return null;
        }
    }

    private void publishDriftSignal(Long settlementId, String reason) {
        if (!kafkaEnabled) {
            return;
        }
        SignalEvent event = new SignalEvent(UUID.randomUUID().toString(), "MISMATCH", settlementId, null,
                reason, "reconciliation", Instant.now());
        try {
            kafkaTemplate.send(KafkaTopics.SIGNAL_EVENTS, String.valueOf(settlementId), event);
        } catch (Exception e) {
            log.warn("Failed to publish drift signal for settlement {}: {}", settlementId, e.getMessage());
        }
    }
}
