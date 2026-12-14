# Reconciliation Service (`week-06-reconciliation-service`)

Port **8094** · package `in.codekerdos.reconciliation` · database `reconciliation_db`
Built in **Week 7 (Sunday)**.

## Role in the platform

Signal Dispatcher detects anomalies from Kafka/CDC events. This service is a
**deliberately redundant, independent safety net**: on a timer, it calls the
real REST read endpoints of settlement-service, ledger-service and
payout-service directly over `WebClient` — it never touches Kafka or
Debezium to *read* state — and re-derives from scratch whether each
settlement's state is internally consistent. That is the only way to catch
drift the event pipeline missed entirely, e.g. a dropped Kafka message or a
Debezium connector that was down for a window: those failures leave no
event for Signal Dispatcher to react to, but the underlying database rows
are still inconsistent, and this sweep will still find them.

## How it works

`ReconciliationService.sweep()` (`@Scheduled`, every
`app.reconciliation.sweep-interval-ms`):

1. `GET http://settlement-service/settlements` — every settlement.
2. For each, `GET http://ledger-service/ledger-entries?settlementId=` and
   `GET http://payout-service/payouts/{settlementId}`.
3. `detectDrift(settlement, ledger, payout)` — a pure function (unit tested
   with no WebClient/Kafka needed) that flags:
   - `COMPLETED` settlement missing a ledger entry or a payout, or either
     one not in its expected terminal state.
   - `FAILED_COMPENSATED` settlement whose ledger entry was never actually
     `REVERSED` — i.e. the compensation was requested but never confirmed.
   - `PENDING` settlement stuck past `app.reconciliation.stale-pending-threshold-seconds`
     with no ledger entry at all (outbox event likely never arrived), or
     with ledger `POSTED` + payout `COMPLETED` already (the saga's terminal
     `payout-events(PAYOUT_COMPLETED)` was consumed by settlement-service's
     `SagaListener` but never applied — a state settlement-service itself
     should have already reconciled).
   - Amount mismatch between settlement and ledger entry (the same check
     Signal Dispatcher makes synchronously off CDC — this is the
     WebClient-based, always-eventually-catches-it version).
4. Every drift found is published to Kafka topic **`signal-events`** — the
   exact same JSON shape Signal Dispatcher publishes (`eventId`, `type`,
   `settlementId`, `incidentId`, `details`, `source`, `timestamp`), with
   `source="reconciliation"` so AI Ops Service (or a human) can tell which
   pipeline caught it, even though it's consumed identically either way.
5. Every sweep run (whether or not drift was found) is recorded as a
   `SweepRun` row — a self-audit log of the job itself.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/sweep-runs?limit=20` | Sweep run history |

Swagger UI: `http://localhost:8094/swagger-ui.html`

## Run locally (H2, no Docker)

```bash
./mvnw spring-boot:run
```

Uses the `h2` profile by default. `app.services.*-base-url` default to
`http://localhost:8090/8091/8092` — start settlement/ledger/payout services
locally first (or the sweep will just log fetch failures and record a
`SweepRun` with a sweep error, no crash).

## Run with the full platform (Postgres + Kafka + all 6 services)

```bash
cd ../week-06-settlement-service
docker compose up --build
```
