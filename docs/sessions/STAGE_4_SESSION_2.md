# Stage 4 · Session 2 - Durable Offline Submission

**Status:** Implementation checkpoint complete

**Date:** 2026-08-17

## Outcome

Let a resident submit a valid maintenance request without waiting for FastAPI
or requiring a working connection.

## Android data flow

- submission first writes the complete request and selected photo URI into a
  Room-backed pending queue;
- the draft is cleared only after that durable local write succeeds;
- the pending request appears immediately with a local reference and a
  `Waiting to send` status;
- one uniquely named WorkManager job is scheduled for each stable
  `clientRequestId` and waits for a connected network;
- temporary connection and server failures use exponential retry;
- permanent request failures remain visible as `Send failed` instead of being
  silently discarded;
- after FastAPI accepts the request, one Room transaction inserts the real
  server ticket and removes its local pending copy;
- a normal server refresh also reconciles any pending request whose stable
  client ID already exists on the backend.

The backend already treats `clientRequestId` as an idempotency key. If Android
sent a request but lost the response, a retry receives the existing ticket
instead of creating a duplicate.

Room schema version 5 adds `pending_resident_requests`. The application object
now owns the app container so WorkManager can reach the same synchronization
dependencies even when no activity is open.

## Verification

- all 43 Android unit tests passed;
- Android lint completed with zero errors;
- the application and instrumentation-test sources compile;
- the Room 4-to-5 migration validates against the exported schema;
- an instrumentation test covers closing and reopening Room with a queued
  request and its photo URI;
- device-only tests could not run because no emulator or phone was connected.

## Current boundary

Offline creation is queued, but resident repair reviews are still online-only.
A permanently rejected request is kept and explained, but editing and manually
retrying that failed queue item needs a later recovery UI.

## Next checkpoint

Stage 4 · Session 3 should provide queue recovery controls and decide which
other ticket mutations, starting with resident review, need durable offline
delivery.
