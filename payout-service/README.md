# Payout Service (`week-06-payout-service`)

Port **8092** · package `in.codekerdos.payout` · database `payout_db`

## Role in the platform

Payout Service is the saga's **last happy-path step and the compensation
trigger**. It consumes `ledger-events(LEDGER_POSTED)`, simulates a payout to
an external rail, and emits `payout-events(PAYOUT_COMPLETED | PAYOUT_FAILED)`.

## The compensation demo (Week 6, Sunday)

`PayoutFailureSwitch` (backed by `app.payout.force-failure` /
`PAYOUT_FORCE_FAILURE` env var, and toggleable live) lets you force every
payout to fail on demand:

```bash
curl -X POST http://localhost:8092/debug/force-failure   # flips the switch
curl http://localhost:8092/debug/force-failure            # check current state
```

With it on, create a settlement on Settlement Service — you'll see
`PAYOUT_FAILED` published, Settlement Service publish
`ledger-events(LEDGER_REVERSAL_REQUESTED)`, Ledger Service reverse the entry,
and the settlement land on `FAILED_COMPENSATED`.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/payouts/{settlementId}` | Read one payout — also the AI Ops tool `getPayoutStatus` |
| `POST` | `/internal/reroute/{settlementId}` | Retry a `FAILED` payout on a backup rail — called by AI Ops auto-remediation |
| `GET`/`POST` | `/debug/force-failure` | Read/toggle the forced-failure switch |

Swagger UI: `http://localhost:8092/swagger-ui.html`

## Run locally (H2)

```bash
./mvnw spring-boot:run
```

## Run with the full platform

See `week-06-settlement-service/docker-compose.yml`.
