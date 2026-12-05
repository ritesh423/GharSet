# Stage 3 · Session 5 - Resident Repair Review

**Status:** Implementation checkpoint complete

**Date:** 2026-08-16

## Outcome

Let the resident inspect the worker's completion note, parts, and after-repair
photo before deciding whether the ticket is actually finished.

## Backend

- `GET /tickets/{ticket_id}/completion-photo` returns evidence only after the
  ticket has been found through the current resident's scope;
- `POST /tickets/{ticket_id}/review` accepts one explicit decision: confirm the
  repair or request more work;
- confirmation requires a rating from 1 to 5;
- requesting rework requires a useful reason of at least 10 characters;
- `expected_version` prevents an old screen from overwriting a newer ticket;
- confirmation performs `AWAITING_CONFIRMATION -> COMPLETED`;
- rework performs `AWAITING_CONFIRMATION -> ASSIGNED`;
- review details and time are stored in SQL.

Alembic revision `20260816_05` adds resident rating, feedback, and review time.
The completion image remains behind an API route rather than exposing its local
storage key.

## Android

- the resident detail page displays the worker's completion proof;
- the resident can choose **Repair is complete** or **Needs more work**;
- completing a ticket includes a 1-to-5 rating and optional feedback;
- rework requires an explanation before the request can be sent;
- validation and submission errors stay inside ViewModel-owned form state;
- the successful server response replaces the ticket in the repository, so the
  detail, home counts, request filters, and status all update from one source.

## Verification

- 34 backend tests passed;
- 36 Android unit tests passed;
- Ruff and Android lint passed;
- Android application and instrumentation-test sources compile;
- the local database upgraded to `20260816_05`;
- a live protected-photo request returned the stored PNG;
- a live resident confirmation changed an awaiting ticket from version 4 to
  completed version 5 and stored its rating and feedback;
- the Compose journey was compiled but not run because no emulator or phone was
  connected.

## Current boundary

All three workspaces still use fixed demo identities until authentication is
introduced. A rework decision returns the ticket to its assigned worker, but a
clear worker-facing rework message and an immutable event timeline are still
needed.

## Next checkpoint

Stage 3 · Session 6 should make the rework loop clear to the worker and record
immutable ticket events so every important status change can be explained.
