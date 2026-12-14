# Settlement Service (`week-06-settlement-service`)

Port **8090** · package `in.codekerdos.settlement` · database `settlement_db`

## Role in the platform

Settlement Service is the **saga orchestrator** of the Self-Healing Settlement
Platform. It is the only service in Project 3 that uses the **transactional
outbox pattern**:

1. `POST /settlements` inserts a `Settlement` row (status `PENDING`) and an
   `outbox_events` row **in the same local transaction**
   (`SettlementService.createSettlement`, `@Transactional`).
2. `OutboxRelay` polls unpublished outbox rows every 2s and publishes them to
   Kafka topic **`settlement-events`** (`SETTLEMENT_INITIATED`). Because the
   DB write and the "must publish" fact commit atomically, there is never a
   settlement with no matching event — even if the process crashes right
   after the transaction commits.
3. Ledger Service consumes `SETTLEMENT_INITIATED`, posts a pending ledger
   entry, emits `ledger-events(LEDGER_POSTED)`.
4. Payout Service consumes `LEDGER_POSTED`, attempts a payout, emits
   `payout-events(PAYOUT_COMPLETED|PAYOUT_FAILED)`.
5. **`SagaListener`** in this service consumes both `ledger-events` and
   `payout-events` and drives the saga to its terminal state:
   - `PAYOUT_COMPLETED` → `Settlement.status = COMPLETED`.
   - `PAYOUT_FAILED` → publishes `ledger-events(LEDGER_REVERSAL_REQUESTED)`
     (compensation), and once Ledger Service confirms with `LEDGER_REVERSED`,
     `Settlement.status = FAILED_COMPENSATED`.

Every Postgres row change on `settlements` is also captured by Debezium CDC
(`settlement.public.settlements`) — that is what Signal Dispatcher and
Reconciliation Service watch, independently of whether the Kafka events above
were delivered.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/settlements` | Create a settlement, kicks off the saga |
| `GET` | `/settlements/{id}` | Read one — also an AI Ops tool (`getSettlementById`) |
| `GET` | `/settlements` | List all |
| `POST` | `/internal/retry/{settlementId}` | Re-queue `SETTLEMENT_INITIATED` for a stuck `PENDING` settlement — called by AI Ops auto-remediation |

Swagger UI: `http://localhost:8090/swagger-ui.html`

## Run locally (H2, no Docker)

```bash
./mvnw spring-boot:run
```

Uses the `h2` profile by default — in-memory DB, no Kafka required for the
REST endpoints to respond (`OutboxRelay` will just log failed sends if no
broker is reachable and retry on the next tick).

## Run with the full platform (Postgres + Kafka + Debezium + all 6 services)

```bash
docker compose up --build
```

This is the primary `docker-compose.yml` for Project 3 — it also builds and
starts `ledger`, `payout`, `signal-dispatcher`, `reconciliation`, and
`ai-ops` from their sibling folders. See the compose file for the full
topology (Postgres with 6 databases, KRaft Kafka, Kafka Connect + Debezium,
Zipkin).

## Production note

`/internal/*` has no auth in this classroom build — in production it would
sit behind network policy (only reachable from other services' pods/VPCs) or
a service-to-service JWT, the same `JwtService`/`JwtAuthFilter` shape used in
Project 2.
