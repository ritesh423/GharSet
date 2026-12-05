# Delivery roadmap

The stage number tells us where the product is. The session number identifies
a focused implementation and explanation checkpoint within that stage.

## Status

| Stage | Outcome | Status |
|---|---|---|
| 0 | Product definition and validation | Workflow modeled; research ongoing |
| 1 | Android product skeleton | Complete |
| 2 | Resident ticket vertical slice | In progress |
| 3 | Manager and worker workflow | Not started |
| 4 | Offline-first synchronization | Not started |
| 5 | Notifications, evidence, and optional test payment | Not started |
| 6 | Quality, pilot, and portfolio proof | Not started |

## Stage 0 - Product definition and validation

### Session 1 - Product Definition and Repository Baseline

- establish the product problem and narrow first journey;
- define MVP boundaries and explicit non-goals;
- create a user-research plan;
- record the initial design direction;
- establish session and learning tracking.

### Session 2 - Workflow Model and Role Rules

- define a testable ticket lifecycle and exceptions;
- define role permissions and backend authority;
- bound offline behavior for each role;
- map the role-aware Android screens;
- prepare workflow-specific validation questions.

The workflow is modeled but not validated. Selecting a pilot property and
collecting initial interview evidence remain Stage 0 requirements.

### Session 3 - Executable Ticket Contract

- implement states, actions, roles, and transition rules as pure Python;
- test the main apartment repair journey and invalid actions;
- draft the first data records and API surface;
- define API errors, retry identifiers, record versions, and transaction rules.

### Exit criteria

- one narrow pilot context is selected;
- the primary workflow is supported by user evidence;
- roles and permissions are clear enough to model;
- MVP and non-goals are agreed;
- the first screen map and state flow are understandable.

The technical contract is ready, but Stage 0 remains open until early user
evidence supports or changes the workflow assumptions.

## Stage 1 - Android product skeleton

- create the Kotlin/Compose project;
- introduce design tokens and the LocalFix theme;
- add navigation and role-aware application structure;
- implement realistic local sample data;
- add baseline unit and Compose UI tests.

### Session 1 - Android Project Foundation

- create the Android application and Gradle wrapper;
- use built-in Kotlin with the Compose compiler plugin;
- centralize colors, typography, spacing, corners, and status colors;
- render the resident home shell from sample apartment data;
- add a Compose UI test for the primary home information;
- build the app and test APK, run lint, and inspect the emulator rendering.

### Session 2 - Navigation and Role Selection

- add a role chooser for residents, property managers, and workers;
- hold the selected workspace in saveable app state;
- add functional Home, Requests, and Profile resident destinations;
- preserve destination state and prevent duplicate navigation entries;
- add initial manager and worker workspace shells;
- test the resident navigation journey and workspace switching on an emulator.

### Session 3 - Resident State Architecture

- separate resident records from screen-specific UI state;
- place local sample records behind a repository interface;
- provide dependencies through a small application container;
- introduce a resident ViewModel with lifecycle-aware StateFlow collection;
- move request filtering from the composable into ViewModel actions;
- unit test state mapping and filtering, then verify the full Compose journey.

## Stage 2 - Resident ticket vertical slice

- build request creation and photo selection;
- store drafts locally;
- implement ticket list and detail screens;
- connect the first complete Compose-to-API-to-database path.

### Session 1 - Request Creation and Draft State

- define a typed resident request draft and validation errors;
- build category, title, description, urgency, and access-window inputs;
- preserve the draft in ViewModel state while navigating during the app session;
- submit valid drafts through the repository as new `OPEN` requests;
- return to an automatically updated request list;
- test validation, repository creation, and the full Compose form journey.

### Session 2 - Durable Request Drafts with Room

- add Room, KSP code generation, and an exported database schema;
- model the current request draft as a single durable database row;
- keep Room behind a request-draft repository interface;
- autosave meaningful form edits and restore them in a new ViewModel;
- clear the durable draft after submission or explicit discard;
- test ViewModel behavior and persistence across a real database reopen.

### Session 3 - Durable Photo Evidence

- open Android Photo Picker without requesting broad gallery permission;
- persist read access to the resident-selected image URI;
- preview, replace, and remove one photo in the request form;
- autosave the photo URI with the rest of the Room draft;
- migrate existing databases from version 1 to version 2 safely;
- carry the photo reference into the locally created maintenance request;
- test migration, restore, removal, submission, and Compose rendering.

### Session 4 - Resident Request Details

- map full maintenance records into screen-ready detail state;
- navigate by request ID from both Home and Requests;
- show status, description, service, urgency, access, assignment, and photo;
- share one status-badge component between list and detail screens;
- hide main bottom navigation while viewing one request;
- test existing and newly submitted request-detail journeys.

### Session 5 - FastAPI Request Foundation

- create a running FastAPI application and health endpoint;
- define validated request and response schemas;
- implement resident ticket creation, list, and detail routes;
- use `client_request_id` to make creation retries safe;
- enforce resident visibility at the repository boundary;
- keep storage replaceable through a repository protocol;
- test the API through HTTP-style requests and run it with Uvicorn.

### Session 6 - Durable SQL Ticket Persistence

- replace the running app's temporary in-memory repository with SQLAlchemy;
- model one deliberately narrow ticket table;
- introduce configurable database URLs and the PostgreSQL driver;
- add the first Alembic schema migration;
- use zero-setup SQLite for local development and automated tests;
- prove persistence across repository, engine, and Uvicorn restarts;
- preserve duplicate protection and resident visibility in SQL queries.

### Session 7 - Android API Repository

- add an Android HTTP client for the existing ticket API;
- map API request and response models at the data boundary;
- replace `SampleResidentRepository` in the running app;
- persist the client request UUID with the Room draft for safe retries;
- represent loading and network failures honestly in resident state;
- keep raw server UUIDs internal and show short resident references;
- verify the first Android-to-FastAPI-to-database journey.

### Session 8 - Remote Ticket Recovery and Empty States

- refine app-start refresh and explicit retry behavior;
- test server-unavailable and recovery journeys in Compose;
- distinguish initial empty, loading, stale, and failed states;
- decide whether submitted tickets also need a Room cache before Stage 4;
- prepare the resident slice for manager assignment work.

## Stage 3 - Manager and worker workflow

- implement prioritization and assignment;
- enforce allowed ticket transitions on the server;
- build the worker job queue and completion-evidence flow;
- record immutable status events.

## Stage 4 - Offline-first synchronization

- make Room the Android read source;
- queue mutations with client-generated identifiers;
- synchronize through WorkManager;
- handle retries, duplicate requests, and conflicts;
- expose honest offline and synchronization UI states.

## Stage 5 - Supporting product capabilities

- notify users through FCM;
- upload evidence independently and retry safely;
- add manager reporting;
- add Razorpay Test Mode only if the validated workflow needs payment.

## Stage 6 - Quality, pilot, and portfolio proof

- test domain rules, API integration, and the primary Compose journey;
- run checks through GitHub Actions;
- review accessibility, privacy, and security limitations;
- deploy a staging build and run a small pilot;
- publish measured results, screenshots, and a short demo.
