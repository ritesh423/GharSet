# Stage 2 · Session 1 - Request Creation and Draft State

**Status:** Implementation checkpoint complete

**Date:** 2026-08-05

## Outcome

Create the first working resident request journey from form entry to a new
local `OPEN` request displayed in the resident list.

## Implemented

- typed request draft containing category, title, description, urgency
  suggestion, and preferred access window;
- field-level validation for category, title, and description;
- character limits for short title and description;
- full Compose request form with back and discard actions;
- draft preservation in the resident ViewModel during in-app navigation;
- repository mutation for creating a locally generated `OPEN` request;
- automatic request-list refresh through repository StateFlow;
- request filter reset to All after successful submission;
- submission failure state ready for a future persistent repository;
- explicit light status-bar icons over LocalFix navy headers.

## Current request path

The resident opens the form, edits `RequestDraft`, and submits it through the
resident ViewModel. The ViewModel validates and maps the draft to
`NewMaintenanceRequest`. `SampleResidentRepository` adds an `OPEN` request and
updates its StateFlow. The combined resident UI state updates automatically,
and navigation returns to the Requests destination.

## Verification

- five resident ViewModel unit tests passed;
- debug and Android test APKs assembled successfully;
- Android lint completed successfully;
- both Compose emulator tests passed on `Medium_Phone_API_36.1`;
- the emulator journey entered a real form, submitted it, and found the new
  request in the list;
- the form was visually inspected at 1080 x 2400 from header to submit action.

## Current boundary

The draft lives only in ViewModel memory, so it survives navigation but not a
process death or app restart. The created request also lives only in the sample
repository. Photo selection, Room persistence, backend submission, and retry
handling are intentionally not part of this checkpoint.

## Next checkpoint

Stage 2 · Session 2 should make request drafts durable with Room before adding
photo selection or network submission.
