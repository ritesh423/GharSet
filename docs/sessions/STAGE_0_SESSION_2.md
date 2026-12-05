# Stage 0 · Session 2 - Workflow Model and Role Rules

**Status:** Implementation checkpoint complete

**Date:** 2026-08-04

## Outcome

Convert the broad maintenance journey into a version-zero workflow that is
specific enough to design and test while remaining honest about missing user
validation.

## Added

- a ticket state machine including confirmation, rework, blocking, and
  cancellation paths;
- a role-permission matrix for residents, managers, and workers;
- a per-role offline contract;
- synchronization safety rules for retries and concurrent updates;
- an Android screen map for one role-aware application;
- interview questions targeted at the riskiest workflow assumptions.

## Decisions

- use one Android application with explicit role-aware navigation;
- use the backend as the authority for permissions and ticket state;
- keep `DRAFT` local and make `OPEN` the first server state;
- require resident confirmation after worker completion evidence;
- allow rework before confirmation but keep completed tickets terminal;
- make manager mutations online-only in the MVP;
- synchronize media independently from ticket text and state transitions;
- postpone notifications and payment until the primary journey works.

## Evidence level

Every workflow decision is currently a product hypothesis. No interviews were
provided during this session, so none of these decisions are labeled validated.

## Next checkpoint

Stage 0 · Session 3 should turn this workflow into a technical contract: core
entities, transition commands, API endpoints, error responses, and offline
conflict behavior. Real interview findings should be incorporated as soon as
they are available.
