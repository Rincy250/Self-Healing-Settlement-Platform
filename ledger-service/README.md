# Ledger Service (`week-06-ledger-service`)

Port **8091** · package `in.codekerdos.ledger` · database `ledger_db`

## Role in the platform

Ledger Service is a **saga participant** (not the orchestrator — that's
Settlement Service). It reacts to two inbound events on Kafka:

- `settlement-events(SETTLEMENT_INITIATED)` → posts a `LedgerEntry` row
  (idempotent on `settlementId` — a redelivered outbox event just re-publishes
  instead of double-posting) and emits `ledger-events(LEDGER_POSTED)`.
- `ledger-events(LEDGER_REVERSAL_REQUESTED)` (published by Settlement Service
  when payout fails) → marks the entry `REVERSED` and confirms with
  `ledger-events(LEDGER_REVERSED)` — this confirmation is what lets Settlement
  Service safely set `FAILED_COMPENSATED`.

Every insert/update on `ledger_entries` is also captured by Debezium CDC
(`ledger.public.ledger_entries`) — Signal Dispatcher compares this against
the settlement's amount to detect a `MISMATCH` anomaly independently of the
Kafka path.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/ledger-entries?settlementId=` | Read entries for one settlement — also the AI Ops tool `getLedgerEntries` |

Swagger UI: `http://localhost:8091/swagger-ui.html`

## Run locally (H2)

```bash
./mvnw spring-boot:run
```

## Run with the full platform

See `week-06-settlement-service/docker-compose.yml` — that's the single
compose file for all six Project 3 services plus Postgres/Kafka/Debezium/Zipkin.
