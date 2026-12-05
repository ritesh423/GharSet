# Stage 3 · Session 3 - Worker Queue and Start Work

**Status:** Implementation checkpoint complete

**Date:** 2026-08-16

## Outcome

Give the maintenance worker a private assigned-job queue and one safe action
that moves their own job from assigned to in progress.

## API

- `GET /worker/tickets` lists tickets assigned to the current worker;
- `POST /worker/tickets/{ticket_id}/start` starts one assigned job;
- the start body contains the ticket's `expected_version`.

The repository query checks both property and worker ID. A ticket assigned to a
different worker looks missing instead of revealing private job information.

## Android flow

- choosing the maintenance-worker workspace opens the real worker queue;
- the queue shows ready-to-start and in-progress counts;
- every job shows its apartment, priority, access window, and status;
- opening a job shows the resident description and visit plan;
- starting work changes the job to in progress and removes the start action;
- loading, empty, stale, and failed states remain distinct.

## Persistence

Alembic revision `20260816_03` adds an index across assigned worker, status, and
updated time for the worker queue. Starting a job increments its version and is
stored in SQL.

## Verification

- 28 backend tests passed;
- 29 Android unit tests passed;
- Ruff lint and formatting checks passed;
- Android lint passed;
- Android application and instrumentation-test sources compile;
- the live Uvicorn worker queue returned HTTP 200;
- the instrumentation journey was not run because no emulator or phone was
  connected.

## Current boundary

Arun Kumar is still the fixed demo worker until authentication is introduced.
Completion evidence, parts used, and the move to resident confirmation belong
to the next worker checkpoint.

## Next checkpoint

Stage 3 · Session 4 should let an in-progress worker job record parts and photo
evidence, then submit the repair for resident confirmation.
