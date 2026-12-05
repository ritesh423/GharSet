# Stage 3 · Session 2 - Android Manager Queue and Assignment

**Status:** Implementation checkpoint complete

**Date:** 2026-08-16

## Outcome

Replace the Android manager placeholder with a real property queue. A manager
can now open a resident request, set the final priority, choose an eligible
worker, and assign the request through FastAPI.

## Android flow

- choosing the property-manager workspace opens the live manager queue;
- the queue separates requests needing assignment from assigned work;
- every card shows the apartment, resident suggestion, status, and worker;
- opening a request shows its issue details and access window;
- matching worker specialties are marked as the best match;
- assignment needs both a final priority and a worker;
- a successful assignment returns to the refreshed queue.

## Architecture

- `ManagerTicketApi` owns the three manager HTTP calls;
- `ApiManagerRepository` maps backend JSON into Android manager models;
- `ManagerViewModel` combines queue data with temporary form selections;
- `ManagerNavigation` owns the queue-to-assignment route;
- the Compose screens only render state and send user actions upward.

Resident urgency and manager priority remain separate. The app sends only a
worker ID, and FastAPI remains responsible for checking that the worker is
trusted, active, and belongs to the same property.

## Verification

- all 23 Android unit tests passed;
- the debug app and instrumentation-test sources compile;
- Android lint passed;
- the navigation test covers the full manager assignment journey;
- no emulator or physical device was connected, so the instrumentation test was
  compiled but not executed in this session.

## Next checkpoint

Stage 3 · Session 3 should begin the worker vertical slice: load assigned jobs,
open job details, and let a worker start an assigned request safely.
