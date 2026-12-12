# AI Ops Service (`week-06-ai-ops-service`)

Port **8095** · package `in.codekerdos.aiops` · database `aiops_db`
Built in **Week 8 (Saturday)**.

## Role in the platform

The autonomous operator. It is the only service in Project 3 that calls
Groq, and the only one that can act on the other services' `/internal/*`
endpoints without a human in the loop.

## Flow

1. `SignalListener` consumes Kafka topic **`signal-events`** — the exact
   same JSON shape published by both `signal-dispatcher-service`
   (event-driven anomaly detection) and `reconciliation-service`
   (scheduled sweep), so AI Ops treats both origins identically.
2. `AiOpsService.diagnose()` calls Groq via Spring AI's `ChatClient`, with
   four `@Tool`-annotated methods on `AiOpsDiagnosticTools` registered via
   `.tools(diagnosticTools)`:
   - `getSettlementById` → `GET settlement-service/settlements/{id}`
   - `getLedgerEntries` → `GET ledger-service/ledger-entries?settlementId=`
   - `getPayoutStatus` → `GET payout-service/payouts/{settlementId}`
   - `getRecentIncidents` → `GET signal-dispatcher-service/incidents`
   Groq uses these to investigate before deciding, and returns a **forced
   JSON** `DiagnosisDecision` (`action`, `rootCause`, `summary`) — never
   free-text parsed. `action` is exactly one of `RETRY_SETTLEMENT`,
   `REROUTE_PAYOUT`, `ESCALATE`.
3. `AiOpsService.applyDecision()`:
   - `RETRY_SETTLEMENT` → `POST settlement-service/internal/retry/{id}`
     (auto-remediation).
   - `REROUTE_PAYOUT` → `POST payout-service/internal/reroute/{id}`
     (auto-remediation).
   - `ESCALATE` (the safe default, including when Groq is unavailable) →
     no remediation call; an `Incident` row is persisted with the generated
     summary for a human to read.
4. Every diagnosis — remediated or escalated — is persisted as an
   `Incident` row and exposed via `GET /incidents/{id}`.

The whole Groq round-trip is wrapped in `@CircuitBreaker` + `@Retry` +
`@Bulkhead` (named instance `groqDiagnosis`); if Groq is down, diagnosis
degrades to a safe `ESCALATE` with a fixed summary instead of hanging the
Kafka listener thread or dropping the signal.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/incidents` | List all AI Ops diagnoses |
| `GET` | `/incidents/{id}` | One diagnosis — action taken, root cause, generated summary |

Swagger UI: `http://localhost:8095/swagger-ui.html`

## Run locally (H2, no Docker)

```bash
export GROQ_API_KEY=your-key-here
./mvnw spring-boot:run
```

Without `GROQ_API_KEY` set, every diagnosis call fails and falls back to
`ESCALATE` (see `fallbackDiagnosis`) — the service still starts and still
records an Incident per signal, just without an AI-generated root cause.

## Run with the full platform (Postgres + Kafka + all 6 services)

```bash
cd ../week-06-settlement-service
docker compose up --build
```
