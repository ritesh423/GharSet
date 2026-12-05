# Learning log

This file keeps explanations proportional to the learner's existing knowledge.
It is not a scorecard.

## Code style preference

- Avoid comments that repeat what readable code already says.
- When a function needs explanation, prefer one short, natural-language line.
- Add longer comments only when they explain a non-obvious reason or safety
  constraint.

## Current knowledge profile

| Topic | Familiarity | Notes |
|---|---|---|
| Kotlin | To confirm | |
| Jetpack Compose | Familiar | Existing Android UI experience |
| Material theming | To confirm | |
| Gradle | To confirm | |
| Android architecture | To confirm | |
| Coroutines and Flow | To confirm | |
| Room | To confirm | |
| WorkManager | To confirm | |
| HTTP and REST APIs | Learning | First backend API session; depth to classify |
| FastAPI | New | Learner explicitly identified this as completely new |
| PostgreSQL | New | Not implemented yet; explain from first principles in Session 6 |
| Testing and CI | To confirm | |

## Explanation method

After each implementation checkpoint, classify important concepts as:

- **Familiar** - explain only LocalFix-specific decisions.
- **Partial** - connect the known pieces and fill the gaps.
- **New** - explain the mental model, implementation, failure cases, and a
  small example before moving on.

## Session learning entries

### Stage 0 · Session 1 - Product Definition and Repository Baseline

**Feedback:** The learner understood the complete walkthrough.

- product scope versus feature list - Familiar;
- MVP boundaries and explicit non-goals - Familiar;
- exit criteria - Familiar;
- design tokens - Familiar;
- offline-first as a product requirement - Familiar at product level; revisit
  implementation details during Stage 4.

### Stage 0 · Session 2 - Workflow Model and Role Rules

**Feedback:** The learner understood the complete walkthrough and requested
simpler explanations focused mainly on the code currently being written.

- state machines and transition guards - Familiar;
- role-based access control versus hidden UI - Familiar;
- terminal states and immutable history - Familiar;
- idempotency identifiers - Familiar;
- optimistic concurrency with record versions - Familiar;
- separating media synchronization from ticket mutations - Familiar.

### Stage 0 · Session 3 - Executable Ticket Contract

Concepts to classify after the walkthrough:

- Python enums used for a fixed set of values;
- immutable data classes;
- data-driven workflow rules;
- domain-specific exceptions;
- unit tests and expected failures;
- keeping business rules independent from frameworks.

**Follow-up:** The learner understood the session. Transition-rule tables were
new and received an additional plain-language explanation.

### Stage 1 · Session 1 - Android Project Foundation

**Feedback:** The learner already knew every concept covered in this session
from Android and Jetpack Compose work.

- Gradle wrapper and version catalog - Familiar;
- Android application module and source sets - Familiar;
- Compose entry point from `MainActivity` - Familiar;
- UI state separated from composable rendering - Familiar;
- Material color scheme and custom status tokens - Familiar;
- Compose instrumentation test - Familiar;
- compiler, lint, and emulator visual verification - Familiar.

### Stage 1 · Session 2 - Navigation and Role Selection

Concepts to classify after the walkthrough:

- app-level role state with `rememberSaveable`;
- `NavController`, `NavHost`, destinations, and routes;
- navigation back stack and `popUpTo`;
- one shared `Scaffold` around resident destinations;
- state restoration and avoiding duplicate destinations;
- test tags and full navigation journey tests.

### Stage 1 · Session 3 - Resident State Architecture

Concepts to classify after the walkthrough:

- repository interfaces and replaceable data sources;
- manual dependency injection with an app container;
- domain/data models versus screen UI models;
- ViewModel ownership of presentation state and user actions;
- `StateFlow`, `combine`, and lifecycle-aware collection;
- state-down and actions-up Compose flow;
- coroutine dispatcher rules and ViewModel unit tests.

**Follow-up:** `combine` was new and received an additional explanation using
repository data and the selected request filter as the two changing inputs.

### Stage 2 · Session 1 - Request Creation and Draft State

Concepts to classify after the walkthrough:

- explicit immutable draft state;
- field-level validation errors as state;
- mapping a UI draft into a repository input model;
- updating a StateFlow-backed repository after a mutation;
- one-time submission results and navigation consumption;
- in-memory draft lifetime versus durable Room storage;
- testing lazy form content with Compose UI tests.

### Stage 2 · Session 2 - Durable Request Drafts with Room

**Feedback:** The learner understood every concept in this session and marked
all of them as familiar.

Concepts to classify after the walkthrough:

- Room entity, DAO, and database responsibilities;
- using a fixed primary key for one current draft;
- type converters for storing Kotlin enums in SQLite;
- repository boundaries between Room and the ViewModel;
- KSP-generated Room implementation code;
- restoring one saved value from a Flow with `first()`;
- autosaving immutable UI state after each form edit;
- clearing durable state after submit or discard;
- in-memory test repositories versus real database-reopen tests;
- exported Room schemas and future database migrations.

### Stage 2 · Session 3 - Durable Photo Evidence

**Feedback:** Photo picking was new because the learner had not implemented it
before. After a focused code example covering the picker contract, returned
URI, and persistable permission, the learner understood the full session.

Concepts to classify after the walkthrough:

- Android Photo Picker versus broad media permissions;
- Activity Result contracts in Compose;
- `content://` URI references versus filesystem paths or image bytes;
- persistable URI read permissions and releasing unused grants;
- Coil `AsyncImage` for asynchronous content-URI decoding;
- keeping photo metadata in immutable draft state;
- carrying a photo reference from draft to a submitted request;
- Room schema versions and manual `1 → 2` migrations;
- migration tests that preserve existing rows;
- dependency-version alignment on the instrumentation runtime classpath.

### Stage 2 · Session 4 - Resident Request Details

**Feedback:** The learner understood every concept covered in the session.

Concepts to classify after the walkthrough:

- parameterized Navigation Compose routes such as `requests/{requestId}`;
- passing a stable record ID instead of a complete object during navigation;
- looking up reactive detail state from a map keyed by request ID;
- mapping domain enums into human-readable presentation labels;
- keeping a screen composable independent from repositories and domain models;
- extracting one shared status component to prevent visual inconsistency;
- handling a missing request ID without crashing;
- testing the same detail destination through two navigation entry points.

### Stage 2 · Session 5 - FastAPI Request Foundation

**Starting context:** FastAPI is completely new to the learner, and backend
concepts need slower, code-focused explanations. PostgreSQL should be announced
explicitly before its first implementation session.

**Feedback:** The learner understood the session overall and requested a
deeper explanation of Pydantic validation and Uvicorn. Both were explained from
the incoming-JSON and running-server mental models. Property onboarding was
also discussed, but the learner asked to avoid adding that complexity now.

Concepts to classify after the walkthrough:

- a backend server and the request-response cycle;
- HTTP methods, paths, JSON bodies, and status codes;
- FastAPI application creation and Uvicorn's role;
- API routes and automatic OpenAPI documentation;
- Pydantic request validation and response schemas;
- dependency injection with `Depends`;
- domain models versus API schemas;
- service-layer orchestration;
- repository protocols and replaceable persistence;
- UUIDs generated by clients and servers;
- idempotent creation using `client_request_id`;
- tenant visibility and safe not-found responses;
- HTTP-style API tests with `TestClient`.

### Stage 2 · Session 6 - Durable SQL Ticket Persistence

**Follow-up:** The learner understood unique constraints and asked for a short
comparison with unique indexes. The explanation covered the constraint as the
business/data rule and the unique index as the fast enforcement mechanism
normally created by the database.

Concepts to classify after the walkthrough:

- process memory versus durable database storage;
- SQLite for zero-setup development versus PostgreSQL deployment;
- configurable database connections through `DATABASE_URL`;
- SQLAlchemy engines, sessions, mapped records, and queries;
- domain `Ticket` versus database `TicketRecord`;
- repository protocols and SQL-backed adapters;
- unique constraints for retry safety;
- indexes for resident-scoped queries and ordering;
- Alembic revisions, upgrades, and schema history;
- testing persistence by closing and rebuilding the database engine;
- migration drift checks between SQLAlchemy metadata and the database.

### Stage 2 · Session 7 - Android-to-FastAPI Ticket Flow

Concepts to classify after the walkthrough:

- emulator host address `10.0.2.2` versus backend `127.0.0.1`;
- Android `INTERNET` permission and debug-only cleartext HTTP;
- JSON serialization names versus Kotlin property names;
- `HttpURLConnection`, HTTP bodies, timeouts, and error status handling;
- API DTOs versus Android domain models;
- remote repository as an adapter behind the existing interface;
- loading, ready, and error states as data rather than hidden side effects;
- preserving the last successful data while a refresh fails;
- stable `client_request_id` stored in the durable Room draft;
- Room schema `2 → 3` migration for retry identity;
- internal server UUID versus short resident-facing ticket reference;
- why Android `content://` photo references cannot be used by the server;
- real Compose-to-FastAPI-to-SQL vertical-slice verification.
