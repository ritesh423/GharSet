# Stage 2 · Session 8 - Remote Ticket Recovery and Empty States

**Status:** Implementation checkpoint complete

**Date:** 2026-08-13

## Outcome

Make remote request loading honest and recoverable. The resident app now tells
the difference between waiting for the first response, receiving a valid empty
list, refreshing existing results, failing before any result, and failing after
a previous successful load.

## State model

| State | Meaning | Resident experience |
|---|---|---|
| Initial loading | No server result exists yet | A focused loading panel replaces misleading zero counts |
| Empty | The server successfully returned no matching requests | A filter-aware empty message is shown |
| Content | The latest server request succeeded with visible requests | Request cards and counts are shown normally |
| Refreshing | A previous result exists and a new request is running | Existing content stays visible with a small refresh notice |
| Failed | The first request failed | A full failure panel explains the problem and offers retry |
| Stale | A refresh failed after an earlier success | Earlier content stays visible with an honest warning and retry |

## Important decisions

- A failed refresh never erases the last successfully loaded requests.
- Creating a ticket no longer changes the whole request list to a loading state;
  the creation form already owns its submission progress.
- Error wording is resident-friendly and does not ask a resident to start a
  backend process.
- Empty messages change with the All, Active, and Completed filters.
- A Room cache for submitted tickets is deferred to Stage 4. The current stale
  result survives refresh failures only while the app process remains alive.
  Adding a partial cache now would duplicate the synchronization design that
  Stage 4 will implement with Room and WorkManager.

## Verification

- Android unit tests passed;
- Android lint passed;
- 10 instrumentation tests passed on `Medium_Phone_API_36.1`;
- repository tests prove that a failed refresh keeps the last successful data;
- ViewModel tests cover loading, empty, failed, and stale mapping;
- Compose tests cover empty, retry, stale-content, and initial-loading screens.

## Current boundary

After a complete process restart, submitted requests still need the backend to
load again because they are not cached in Room. That is an explicit temporary
boundary until the offline synchronization stage.
