# Stage 4 · Session 4 - Durable Resident Reviews

**Status:** Implementation checkpoint complete

**Date:** 2026-08-18

## Outcome

Keep a resident's repair rating or rework request safe when the network is
unavailable instead of requiring the resident to type it again.

## Android

- review submissions are written to a dedicated Room queue before networking;
- WorkManager waits for connectivity and retries temporary API failures;
- a successful response updates the cached ticket and removes the queued review
  in one Room transaction;
- queued review choices survive ViewModel recreation and app restart;
- the request detail page distinguishes a review waiting to send from a review
  that the server rejected;
- failed review choices are restored into the form so they can be corrected and
  submitted again;
- startup reschedules every pending review left in Room;
- a version-conflict retry checks whether the same review already reached the
  server, covering a process stop between the API response and the local write.

## Database

- Room schema version 6 adds `pending_resident_reviews`;
- migration 5→6 preserves the existing request queue;
- no backend schema change was required because duplicate recovery compares the
  queued review with the server's current ticket.

## Verification

- all 53 Android unit tests passed;
- Android lint completed with zero errors;
- the application and instrumentation-test sources compile;
- focused tests cover success, offline retry, permanent rejection, duplicate
  recovery, UI mapping, and the Room migration;
- device-only Compose and migration tests were not executed because no emulator
  or phone was connected.

## Current boundary

Resident reviews are offline-safe. Manager assignment, worker start/completion,
and completion-photo upload are still online-only.

## Next checkpoint

Stage 4 · Session 5 should decide whether to make manager/worker commands use a
shared mutation queue or move to Stage 5 and separate evidence upload from the
worker completion command.
