# Stage 0 · Session 3 - Executable Ticket Contract

**Status:** Implementation checkpoint complete

**Date:** 2026-08-04

## Outcome

Turn the proposed ticket lifecycle into small, executable business-rule code
and prove the main journey and important rejections with automated tests.

## Added

- Python enums for ticket statuses, user roles, and ticket actions;
- a data-driven transition table;
- clear permission and invalid-transition errors;
- a helper that returns actions available to a role;
- unit tests for the main apartment repair journey and failure cases;
- a first data, API, error, and transaction contract.

## Scope boundary

This is domain code, not a running backend. FastAPI routes, PostgreSQL tables,
authentication, persistence, and Android networking will be added in later
stages.

## Next checkpoint

Stage 1 · Session 1 should create the Android/Compose project foundation,
centralize the Workshop Calm design tokens, and render the first role-selection
and resident-home shell using local sample data.
