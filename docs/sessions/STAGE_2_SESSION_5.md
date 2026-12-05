# Stage 2 · Session 5 - FastAPI Request Foundation

**Status:** Implementation checkpoint complete

**Date:** 2026-08-11

## Outcome

Turn LocalFix's ticket contract into a running HTTP API that can create, list,
and retrieve resident maintenance tickets while keeping persistence
replaceable for the next PostgreSQL session.

## Implemented

- FastAPI application factory and Uvicorn entry point;
- `/health` server-health endpoint;
- `POST /tickets` for validated resident ticket creation;
- `GET /tickets` for the active resident's visible tickets;
- `GET /tickets/{ticket_id}` for one visible ticket;
- typed Pydantic request and response models;
- server-created ticket UUID, `OPEN` status, version, and timestamps;
- stable client request UUID used for duplicate-safe retries;
- demo resident context supplied through FastAPI dependency injection;
- service layer separating HTTP code from ticket creation logic;
- repository protocol with a thread-safe in-memory implementation;
- identical not-found responses for unknown and other-resident tickets;
- pinned runtime and development dependencies;
- Ruff lint and formatting checks.

## Request path

The HTTP route receives JSON and Pydantic validates it. The route converts the
validated schema into a `CreateTicketCommand`. `TicketService` adds trusted
resident context and authoritative server fields. `TicketRepository` stores or
returns the ticket. Finally, the route converts the domain ticket into the JSON
response schema.

The layers are intentionally separate:

```text
HTTP route -> validated schema -> service -> repository
```

This lets the next session replace `InMemoryTicketRepository` with PostgreSQL
without changing the HTTP routes or domain ticket model.

## Retry behavior

Android will create `client_request_id` before sending a request. The repository
stores that identifier with the ticket. A repeated `POST` using the same value
returns the existing ticket with `200 OK`; the first request returns
`201 Created`. This prevents an unreliable connection from creating duplicate
maintenance tickets.

## Verification

- all seven existing workflow tests still pass;
- five new API tests pass;
- Ruff lint and format checks pass for all backend code;
- the Uvicorn server started successfully on `127.0.0.1:8000`;
- `/health` returned `200 OK`;
- a real `POST /tickets` returned `201 Created`;
- `GET /tickets` returned the newly created ticket.

## Current boundary

Tickets are stored only in process memory and disappear when Uvicorn stops.
The resident identity is a fixed demo dependency, not authentication. Android
still uses `SampleResidentRepository`, and local `content://` photo URIs are
not sent to the backend because a server cannot read an Android-only URI.

## Next checkpoint

Stage 2 · Session 6 should introduce SQLAlchemy models, configurable database
connections, and migrations, then prove that tickets survive a backend restart
without changing the existing API contract. Use zero-setup local persistence
first and keep the connection ready for PostgreSQL.
