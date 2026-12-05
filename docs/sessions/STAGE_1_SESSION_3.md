# Stage 1 · Session 3 - Resident State Architecture

**Status:** Implementation checkpoint complete

**Date:** 2026-08-05

## Outcome

Replace resident screen-owned sample behavior with a small, testable data and
presentation architecture that can later accept Room and API implementations.

## Implemented

- resident account, request, category, and ticket-status data models;
- repository interface with a local sample implementation;
- application container for manual dependency injection;
- resident ViewModel producing Home, Requests, and Profile UI state;
- StateFlow mapping for repository data and the selected request filter;
- lifecycle-aware state collection in resident navigation;
- data-driven resident profile and request-list header;
- ViewModel-owned All, Active, and Completed request filtering;
- unit tests for state mapping and filter results;
- Compose journey coverage for the Completed filter.

## Data path

`SampleResidentRepository` owns the current records. `ResidentViewModel`
combines those records with user choices and maps them into screen state.
Compose screens receive that state and send actions back to the ViewModel.

The repository can later be replaced by a Room/API-backed implementation
without changing the screen functions.

## Compatibility decision

The project uses Lifecycle 2.10.0. Lifecycle 2.11 requires AGP 9.2, while the
installed Android Studio Panda 2 supports AGP only through 9.1. This keeps the
new architecture compatible with the local IDE toolchain.

## Verification

- three resident ViewModel unit tests passed;
- debug and Android test APKs assembled successfully;
- Android lint completed successfully;
- both Compose emulator tests passed on `Medium_Phone_API_36.1`;
- the emulator journey verified role selection, resident navigation, request
  filtering, profile display, and workspace switching.

## Current boundary

The repository still contains local sample data. There is no Room database,
network client, authentication, or backend connection in this session.

## Next checkpoint

Stage 2 · Session 1 should begin the resident ticket vertical slice with a
request creation form and explicit draft state, built on this architecture.
