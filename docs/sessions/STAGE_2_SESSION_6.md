# Stage 2 · Session 6 - Durable SQL Ticket Persistence

**Status:** Implementation checkpoint complete

**Date:** 2026-08-11

## Outcome

Make submitted backend tickets survive a complete server restart while keeping
the existing API, service, and repository contract unchanged.

## Scope decision

The development machine had no PostgreSQL server or Docker runtime. To avoid
adding system-administration complexity, LocalFix now uses SQLite as its
zero-setup local database. SQLAlchemy's portable UUID types, a configurable
`DATABASE_URL`, Alembic migrations, and the installed Psycopg driver keep the
same persistence layer ready for PostgreSQL when a server is introduced.

This session does not add property onboarding, authentication, invitations, or
extra property tables. Existing demo property, unit, and resident UUIDs remain
the current boundary.

## Implemented

- database URL configuration with a local SQLite default;
- PostgreSQL connection-string example and Psycopg driver;
- SQLAlchemy engine and session-factory creation;
- mapped `tickets` database record;
- SQL repository implementing the existing `TicketRepository` protocol;
- domain-to-database and database-to-domain conversion;
- atomic database commits and duplicate recovery through a unique constraint;
- resident-scoped list and detail SQL queries;
- first Alembic migration creating the ticket table, constraints, and indexes;
- default FastAPI application wired to the SQL repository;
- local database files excluded from Git;
- migration and repository integration tests.

## Persistence path

The route and service still depend only on `TicketRepository`. The running app
now creates a SQLAlchemy engine, a session factory, and
`SqlAlchemyTicketRepository`. A committed SQL transaction writes the ticket to
the database file, so stopping Uvicorn does not remove it.

```text
FastAPI route -> TicketService -> TicketRepository protocol
                                      |
                                      v
                         SqlAlchemyTicketRepository
                                      |
                                      v
                              durable database
```

## Migration

`alembic upgrade head` applies every unapplied schema revision in order. The
first revision creates `tickets`, a unique constraint on `client_request_id`, a
resident-visibility index, and an update-time index. Alembic also maintains its
own version table so it knows which revisions a database already contains.

## Verification

- all 14 backend tests passed;
- two SQL repository tests run against newly migrated temporary databases;
- a ticket survived complete SQLAlchemy engine and repository recreation;
- idempotent retry protection still returned the existing ticket;
- another resident's ticket remained invisible through SQL queries;
- Ruff lint and formatting checks passed across app, tests, and migrations;
- `alembic check` reported no migration/model drift;
- Uvicorn created a ticket, stopped, restarted, and returned the same ticket;
- Python dependency validation reported no broken packages.

## Current boundary

SQLite was executed and verified locally. A real PostgreSQL server was not
installed or claimed as tested. The configured PostgreSQL connection uses the
same repository and migration, but dialect-level integration must be verified
when a PostgreSQL runtime is introduced. Android still uses its sample resident
repository and is not connected to the API.

## Next checkpoint

Stage 2 · Session 7 should add an Android network implementation of
`ResidentRepository` and verify the first Compose-to-FastAPI-to-database
request journey. PostgreSQL runtime validation can remain a focused deployment
step instead of blocking this product slice.
