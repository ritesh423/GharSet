# Stage 1 · Session 2 - Navigation and Role Selection

**Status:** Implementation checkpoint complete

**Date:** 2026-08-05

## Outcome

Turn the single resident mock-up into a role-aware application with working
resident navigation while keeping all screen data local.

## Implemented

- startup workspace chooser for resident, property manager, and maintenance
  worker roles;
- saveable app-level role selection;
- Navigation Compose setup for resident Home, Requests, and Profile routes;
- shared resident bottom navigation with state restoration and duplicate-route
  protection;
- request list with All, Active, and Completed filters;
- resident profile and workspace switching;
- initial manager and worker workspace shells;
- reusable screen header and realistic apartment sample data;
- navigation journey test from role selection through workspace switching.

## Verification

- debug APK assembled successfully;
- Android test APK assembled successfully;
- Android lint completed successfully;
- both Compose emulator tests passed on `Medium_Phone_API_36.1`;
- role chooser, resident home, and request list were visually checked at
  1080 x 2400 for spacing, clipping, and system-bar contrast.

## Testing dependency decision

Compose UI Test resolved an older Espresso 3.5.0 and AndroidX Test Runner 1.5.0
pair that fails before assertions on the API 36.1 emulator. The project pins
the current stable Espresso 3.7.0 and Runner 1.7.0 versions for API-compatible
instrumentation tests.

## Current boundary

The requests, profiles, and manager/worker summaries still use local sample
data. This session establishes screen movement and workspace structure; it does
not connect to the backend or persist the selected role between app installs.

## Next checkpoint

Stage 1 · Session 3 should establish the Android data and presentation
architecture around these destinations before Stage 2 starts the resident
request vertical slice.
