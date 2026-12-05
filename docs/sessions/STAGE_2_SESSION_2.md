# Stage 2 · Session 2 - Durable Request Drafts with Room

**Status:** Implementation checkpoint complete

**Date:** 2026-08-05

## Outcome

Keep an unfinished maintenance request after the resident leaves the form or
Android recreates the app process, while preserving the existing Compose and
ViewModel architecture.

## Implemented

- Room 2.8.4 and KSP 2.3.10 integrated with the existing AGP 9.1 build;
- one `request_drafts` table with a fixed row ID for the current draft;
- Room converters for service category, urgency, and access-window enums;
- observable DAO operations for reading, upserting, and deleting the draft;
- a repository interface that prevents Room types from reaching the UI layer;
- a Room repository for the app and an in-memory repository for fast unit tests;
- application-scoped database construction through the existing app container;
- automatic persistence after category, title, description, urgency, or access
  changes;
- one-time restoration when the resident ViewModel is created;
- durable-draft deletion after successful submission or explicit discard;
- exported version 1 database schema for later migration verification.

## Draft path

An input event reaches `ResidentViewModel`, which first creates the next
immutable `RequestDraft` shown by Compose. The same value is mapped to
`SavedRequestDraft` and passed to `RequestDraftRepository`. In the running app,
`RoomRequestDraftRepository` maps that model to `RequestDraftEntity`, and the
DAO upserts the single row into SQLite.

When a new ViewModel starts, it takes the first draft emitted by the repository
and maps it back into screen state. A user edit made before that first read is
never overwritten. Validation errors, loading state, and submission results are
not persisted because they describe a temporary screen moment rather than the
resident's input.

## Verification

- eight resident ViewModel unit tests passed, including restore, autosave,
  discard, and submit-clear behavior;
- debug and Android test APKs assembled successfully;
- Android lint completed successfully;
- Room generated and exported the version 1 schema;
- all three instrumentation tests passed on `Medium_Phone_API_36.1`;
- the database test saved a draft, closed Room, reopened the same database file,
  restored the row, and cleared it;
- the full resident Compose request journey still passed.

## Current boundary

Only the unfinished request draft is durable. Submitted requests still use the
in-memory sample resident repository, so they do not survive an app restart.
Photos, backend submission, retry queues, migrations, and WorkManager belong to
later checkpoints.

## Next checkpoint

Stage 2 · Session 3 should add resident-selected photo evidence to the draft,
including Android permission-free photo picking, preview/removal behavior, and
a durable reference that can later be uploaded independently.
