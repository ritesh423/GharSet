# Stage 4 · Session 3 - Failed Queue Recovery

**Status:** Implementation checkpoint complete

**Date:** 2026-08-18

## Outcome

Give residents a clear and recoverable result when a queued request cannot be
accepted permanently instead of leaving an unexplained failed card.

## Android

- pending request details explain that the data is saved locally and will send
  automatically when a connection is available;
- failed request details provide explicit retry and discard actions;
- retry changes the Room delivery state back to pending and replaces the old
  completed WorkManager job before sending again;
- if WorkManager scheduling itself fails, the request returns to failed state
  and remains safely stored;
- discard is restricted to failed requests and requires confirmation;
- successful discard emits a one-time navigation event so the detail screen
  closes cleanly;
- active WorkManager-owned requests cannot be manually discarded, avoiding a
  delete-versus-upload race.

## Verification

- all 47 Android unit tests passed;
- Android lint completed with zero errors;
- the application and instrumentation-test sources compile;
- a Compose instrumentation test covers retry, discard confirmation, and the
  final discard callback;
- device-only Compose tests could not run because no emulator or phone was
  connected.

## Current boundary

Failed items can be retried or discarded, but their form fields cannot yet be
edited before retrying. Resident completion reviews and worker/manager writes
are also still online-only.

## Next checkpoint

Stage 4 · Session 4 should make resident repair reviews durable or introduce a
generic mutation queue that later manager and worker actions can share.
