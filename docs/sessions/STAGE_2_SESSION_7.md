# Stage 2 · Session 7 - Android-to-FastAPI Ticket Flow

**Status:** Implementation checkpoint complete

**Date:** 2026-08-12

## Outcome

Replace the running Android app's sample ticket storage with the FastAPI ticket
API and verify one real request from Compose through the backend into durable
SQL storage.

## Implemented

- Android internet permission;
- release-safe API placeholder and emulator-specific debug base URL;
- debug-only cleartext HTTP allowance;
- Kotlin serialization plugin and JSON runtime;
- typed ticket-create and ticket-response network models;
- HTTP client with JSON headers, connection/read timeouts, and error handling;
- `ApiResidentRepository` implementing the existing repository interface;
- API-to-Android model mapping for categories, statuses, access, and urgency;
- human-readable server timestamp labels;
- loading, ready, and connection-error repository state;
- visible loading/error notices and retry actions on Home and Requests;
- default app container wired to the API repository;
- stable `client_request_id` stored with unfinished Room drafts;
- Room schema version 3 and manual `2 → 3` migration;
- short `LF-XXXXXXXX` display references while preserving full UUID identity;
- remote repository unit tests and expanded database migration coverage.

## Network path

The Compose screen still sends user actions to `ResidentViewModel`. The
ViewModel converts a valid draft into `NewMaintenanceRequest` and calls the
repository interface. `ApiResidentRepository` maps it into JSON data and
`HttpTicketApi` sends `POST /tickets`. The returned server ticket is mapped
back into the existing Android model, which updates the repository StateFlow
and recomposes the Requests screen.

```text
Compose -> ViewModel -> ApiResidentRepository -> HttpTicketApi
                                                   |
                                                   v
                                          FastAPI -> SQL database
```

## Emulator address

Uvicorn runs on the Mac at `127.0.0.1:8000`. Inside the Android emulator,
`127.0.0.1` means the emulator itself. Android's special `10.0.2.2` address
forwards to the host Mac, so the debug resource uses
`http://10.0.2.2:8000`. Cleartext HTTP is enabled only in the debug manifest;
release configuration expects HTTPS.

## Retry identity

The client request UUID is generated when a new draft is created, not during
each submit attempt. Room saves it with the rest of the draft. If Android loses
the server response, reopening and resubmitting the draft uses the same UUID,
allowing the backend unique constraint to return the original ticket instead
of creating a duplicate.

## Verification

- all Android unit tests passed, including three remote repository tests;
- six instrumentation tests passed on `Medium_Phone_API_36.1`;
- Room migration `2 → 3` preserved an older draft and added retry identity;
- Room schema version 3 exported successfully;
- Android lint passed;
- the emulator loaded a persisted SQL ticket through `GET /tickets`;
- Compose submitted a resident form through `POST /tickets`;
- FastAPI returned `201 Created`;
- the returned server ticket appeared immediately in Compose;
- the backend database retained both the existing and new ticket.

## Current boundary

The running app needs the local backend process during development. Submitted
tickets are remote-only and are not cached in Android Room, so an app restart
without the server cannot restore them yet. The demo resident context remains
fixed. Photo metadata stays in the local draft, but image bytes are not sent:
a backend cannot access an Android-only `content://` URI. Media upload requires
a separate attachment endpoint and upload flow.

## Next checkpoint

Stage 2 · Session 8 should strengthen loading, empty, failure, and recovery
behavior around remote tickets, then decide whether a small submitted-ticket
Room cache is needed now or should remain part of the full offline-sync stage.
