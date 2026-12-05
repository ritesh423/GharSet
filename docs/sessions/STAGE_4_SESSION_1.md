# Stage 4 · Session 1 - Resident Ticket Cache

**Status:** Implementation checkpoint complete

**Date:** 2026-08-17

## Outcome

Make submitted resident tickets survive Android process death and remain
visible when the backend cannot be reached.

## Android data flow

- Room is now the resident ticket read source;
- API refreshes replace the cached ticket snapshot in one transaction;
- create and review responses are written into the same cache;
- screens continue observing the Room `Flow`, so a database write updates the
  home, request list, and request detail without separate UI mutations;
- a failed refresh keeps cached requests and reports that older data is still
  available;
- completion evidence, ratings, assignment, status, version, and timestamps
  are included in the cached model.

Room schema version 4 adds `resident_tickets` and an `updatedAt` index. Type
converters store ticket enums as text and the parts-used list as JSON.

## Verification

- all 39 Android unit tests passed;
- Android lint passed;
- the application and instrumentation-test sources compile;
- the Room 3-to-4 migration validates against the exported schema;
- an instrumentation test covers closing and reopening the database with a
  submitted ticket, but it could not be executed because no emulator or phone
  was connected.

## Current boundary

This checkpoint makes server-confirmed tickets readable offline. Creating a
new ticket or reviewing work still requires a live connection; durable queued
writes and automatic retry belong to the next checkpoint. The cache also uses
the current fixed demo resident until authentication introduces real account
scoping.

## Next checkpoint

Stage 4 · Session 2 should add an offline mutation queue so a resident can
submit a request without a connection and let Android retry it safely later.
