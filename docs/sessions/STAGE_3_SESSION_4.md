# Stage 3 · Session 4 - Worker Completion Evidence

**Status:** Implementation checkpoint complete

**Date:** 2026-08-16

## Outcome

Let an in-progress worker record what was repaired, list any parts used, attach
an after-repair photo, and send the job to the resident for confirmation.

## Backend

- `POST /worker/tickets/{ticket_id}/completion` accepts multipart form data;
- the server checks worker ownership, status, version, note, parts, image type,
  and the 5 MB photo limit;
- valid submission performs `IN_PROGRESS -> AWAITING_CONFIRMATION`;
- the ticket version increments and evidence metadata is stored in SQL;
- development photos are stored under an ignored local uploads directory;
- evidence storage is behind an interface so cloud object storage can replace
  the local implementation later.

Alembic revision `20260816_04` adds the completion note, JSON parts list, photo
storage key, and submission time.

## Android

- an in-progress job now shows a completion-evidence form;
- the worker enters a note and optional comma-separated parts;
- Android Photo Picker supplies the after-repair photo without gallery access;
- persisted URI access keeps the selected photo readable during submission;
- the HTTP client streams a real multipart upload through `ContentResolver`;
- a successful response replaces the form with a resident-confirmation summary.

## Verification

- 31 backend tests passed;
- 32 Android unit tests passed;
- Ruff lint and formatting passed;
- Android lint passed;
- Android app and instrumentation-test sources compile;
- the local database upgraded to `20260816_04`;
- a live create, assign, start, and multipart completion journey returned
  `AWAITING_CONFIRMATION`, version 4, structured parts, and stored photo proof.

## Current boundary

Local disk is appropriate for development but not multi-server production.
Stage 5 will replace it with object storage and retryable evidence uploads. The
completion draft is currently ViewModel-owned; Stage 4 offline work will make
that draft and upload queue durable.

## Next checkpoint

Stage 3 · Session 5 should let the resident review completion evidence, confirm
the repair, or request rework through the same protected workflow.
