# Stage 4 · Session 5 - Shared Offline Commands

**Status:** Implementation checkpoint complete

**Date:** 2026-08-18

## Outcome

Persist manager assignment and worker start actions before networking so a lost
connection or app restart does not silently lose the action.

## Shared command queue

- Room schema version 7 adds `pending_ticket_commands`;
- a composite ticket/action key prevents duplicate assignment or start entries;
- one WorkManager scheduler and worker handle both supported command types;
- the syncer routes each command to the correct API and retries temporary
  network or server failures;
- a version conflict checks the latest server ticket and treats an already
  applied command as successful;
- unfinished commands are scheduled again when the app process starts.

## Manager and worker behavior

- manager assignment saves the selected priority and worker before scheduling;
- manager cards distinguish assignment waiting, failed, and server-confirmed
  states;
- failed assignments restore the selected priority and worker for correction;
- worker start saves the expected ticket version before scheduling;
- a queued start shows `Waiting to start` and does not unlock completion early;
- failed starts remain retryable from the job detail screen;
- worker completion remains online-only because its photo needs a dedicated
  evidence-upload queue.

## Verification

- all 56 Android unit tests passed;
- Android lint completed with zero errors;
- the app and instrumentation-test APKs compile;
- focused tests cover queued values, retry behavior, duplicate recovery, and
  the Room 6→7 migration source;
- device-only Compose and migration tests were not executed because no emulator
  or phone was connected.

## Current boundary

The commands survive restart, but manager and worker ticket lists are not yet
cached in Room. A role can queue an action while its currently loaded screen is
visible; after an offline restart the background command remains safe, but the
role list itself needs connectivity to reload.

## Next checkpoint

Stage 5 · Session 1 should separate completion-photo upload from the worker
completion command so evidence can be retried without repeating the entire
multipart request.
