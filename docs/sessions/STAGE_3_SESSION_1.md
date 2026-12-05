# Stage 3 · Session 1 - Manager Triage and Assignment Backend

**Status:** Implementation checkpoint complete

**Date:** 2026-08-16

## Outcome

Give the manager a property-wide ticket queue and one safe backend action that
sets the final priority, assigns an eligible worker, and moves an open ticket to
assigned.

## API

- `GET /manager/tickets` lists every ticket in the manager's property;
- `GET /manager/workers` lists the active demo workers eligible for assignment;
- `POST /manager/tickets/{ticket_id}/assignment` assigns one open ticket.

The assignment body contains:

```json
{
  "expected_version": 1,
  "priority": "urgent",
  "worker_id": "40000000-0000-0000-0000-000000000001"
}
```

The client sends only the worker ID. The backend finds the trusted worker name
and rejects unknown, inactive, or wrong-property workers.

## Assignment rules

- only a ticket in `OPEN` can use the first assignment action;
- the manager and ticket must belong to the same property;
- the chosen worker must be active in that property;
- assignment stores manager priority separately from resident urgency;
- a successful assignment changes status to `ASSIGNED` and increments version;
- an outdated `expected_version` returns `409 Conflict` without overwriting the
  current assignment.

## Persistence

Alembic revision `20260816_02` adds nullable `priority` and
`assigned_worker_id` columns plus a property/status/updated-time index for the
manager queue. Existing ticket rows remain valid and unassigned after upgrade.

The local SQLite database is upgraded to `20260816_02`.

## Verification

- 23 backend tests passed;
- Ruff lint and formatting checks passed;
- migration test proved an existing ticket survives the schema upgrade;
- SQL test proved an assignment survives engine recreation;
- API tests cover property visibility, eligible workers, assignment, invalid
  transitions, stale versions, and hidden-property tickets;
- the live FastAPI process returned the manager queue and worker directory.

## Current boundary

The three workers are a fixed demo directory until authentication and property
membership are implemented. Assignment history and reassignment events will be
added with the wider manager/worker workflow rather than overwriting this first
assignment contract.

## Next checkpoint

Stage 3 · Session 2 should connect the Android manager workspace to the manager
queue and worker directory, then let a manager assign an open ticket from the
app.
