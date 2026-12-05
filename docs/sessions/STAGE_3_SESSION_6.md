# Stage 3 · Session 6 - Rework Loop and Ticket History

**Status:** Implementation checkpoint complete

**Date:** 2026-08-17

## Outcome

Make a resident's rework request clear to the assigned worker and preserve an
immutable explanation of every important ticket transition.

## Backend

- a `ticket_events` table now stores one append-only row per transition;
- every event records the actor role, action, previous status, next status,
  resulting ticket version, optional detail, and time;
- ticket updates and their events commit in the same SQL transaction;
- create, assign, start, submit-proof, confirm, and request-rework actions all
  generate events;
- resident, manager, and worker history endpoints apply their existing scope
  before returning events;
- existing tickets receive one system baseline event during migration rather
  than appearing to have empty history.

Alembic revision `20260817_06` creates the event table and its ticket/time
index. The repository exposes event reads but no update or delete function, so
normal application code can only append history.

## Android

- worker tickets now map the resident's rework reason from the API;
- returned jobs show the reason prominently before the worker starts again;
- opening a job loads its event history through the worker-scoped endpoint;
- the activity list shows newest events first while preserving their stored
  order and ticket versions;
- starting work or submitting new proof refreshes the timeline automatically;
- loading, empty, and failed history states are shown separately.

## Verification

- 35 backend tests passed;
- 38 Android unit tests passed;
- Ruff and Android lint passed;
- Android application and instrumentation-test sources compile;
- the local database upgraded to `20260817_06`;
- a live request recorded create, assign, start, submit-proof, and rework events
  with versions 1 through 5;
- the live worker response returned the resident's rework reason and preserved
  the existing worker assignment;
- the Compose journey was compiled but not run because no emulator or phone was
  connected.

## Current boundary

The event log begins with a baseline snapshot for tickets created before this
migration because their older individual transitions cannot be reconstructed.
New tickets receive complete history from creation onward. Real authentication
must replace the fixed demo identities before the audit trail can identify
production users reliably.

## Next checkpoint

Stage 4 · Session 1 should begin offline-first synchronization by making Room
the Android read source for submitted tickets, not only unfinished drafts.
