# Stage 2 · Session 4 - Resident Request Details

**Status:** Implementation checkpoint complete

**Date:** 2026-08-07

## Outcome

Let a resident open an existing or newly created maintenance request and see
the complete information needed to understand the issue and planned visit.

## Implemented

- a parameterized `resident/requests/{requestId}` navigation destination;
- request-card navigation from both the Home and Requests screens;
- reactive detail state keyed by request ID in `ResidentUiState`;
- presentation labels for status, urgency, and access-window domain enums;
- a read-only Compose detail screen for issue and assignment information;
- conditional photo-evidence rendering through Coil;
- a safe missing-request screen for invalid or stale IDs;
- one reusable status badge shared by list and detail screens;
- main bottom navigation hidden while viewing a single request.

## Data and navigation path

`SampleResidentRepository` emits maintenance records through `StateFlow`.
`ResidentViewModel` converts every record into a
`ResidentRequestDetailUiState` and stores it in a map using the request ID as
the key. A request card passes only that stable ID to Navigation Compose. The
detail destination reads the ID from its route and looks up the latest mapped
state, so repository changes can update the open screen without placing a
whole request object in the navigation back stack.

## UI boundary

`ResidentRequestDetailScreen` receives display-ready strings and callbacks. It
does not read a repository, parse navigation arguments, or translate domain
enums. The screen handles layout; the ViewModel handles presentation mapping;
and the navigation graph connects the two.

## Verification

- all nine resident ViewModel unit tests passed;
- all five instrumentation tests passed on `Medium_Phone_API_36.1`;
- the full journey opened an existing request from Home;
- the full journey opened a newly submitted request from Requests;
- description, access window, and assignment were asserted on the detail UI;
- Android lint completed successfully;
- the request detail was visually inspected at 1080 × 2400 with no clipping.

## Current boundary

The detail screen is read-only and has no real status-event timeline yet.
Submitted requests still live in the in-memory sample repository, so they do
not survive a complete app process restart. Photo bytes are referenced by URI
but are not uploaded.

## Next checkpoint

Stage 2 · Session 5 should begin replacing the in-memory submitted-request path
with a real FastAPI request API while keeping the repository boundary used by
the Android screens. PostgreSQL persistence follows after the API contract is
executable and understood.
