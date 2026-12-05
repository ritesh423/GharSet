# Ticket workflow v0

**Validation status:** Product hypothesis - not yet confirmed by user interviews

This document turns the LocalFix product idea into a testable workflow. It is
specific enough to guide UI and API design, but every rule may change when real
residents, managers, and workers describe their process.

## Scope decision

The MVP uses one Android application with role-aware navigation:

- residents see request creation and their own tickets;
- managers see the property queue and assignment actions;
- workers see only jobs assigned to them;
- a user with more than one role can switch role context explicitly.

This keeps the first build and installation model simple. Role permissions are
still enforced by the backend; hiding an Android button is not authorization.

The first pilot supports one property per active session. The data model may
use property identifiers from the beginning, but switching between multiple
properties is not part of the first user journey.

## Primary journey

1. A resident creates a plumbing ticket for a leaking tap.
2. The application records a client-generated request ID before synchronization.
3. A manager reviews the ticket, selects priority, and assigns a plumber.
4. The plumber downloads the job while connected.
5. The plumber starts and updates the job without requiring connectivity.
6. The plumber records parts and at least one completion photo.
7. Text changes and media synchronize independently after reconnection.
8. The resident reviews the result and confirms completion.
9. The resident may submit a rating after confirmation.

Payment and notifications are deliberately absent from this first journey.

## Ticket states

`DRAFT` is an Android-only state and does not exist on the server. All other
states are authoritative server values.

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> OPEN: Resident submits
    OPEN --> ASSIGNED: Manager assigns
    ASSIGNED --> IN_PROGRESS: Worker starts
    IN_PROGRESS --> AWAITING_CONFIRMATION: Worker submits proof
    AWAITING_CONFIRMATION --> COMPLETED: Resident confirms
    AWAITING_CONFIRMATION --> ASSIGNED: Resident requests rework
    OPEN --> CANCELLED: Resident or manager cancels
    ASSIGNED --> CANCELLED: Manager cancels
    IN_PROGRESS --> CANCELLED: Manager cancels with reason
    ASSIGNED --> BLOCKED: Worker reports blocker
    IN_PROGRESS --> BLOCKED: Worker reports blocker
    BLOCKED --> ASSIGNED: Manager resolves or reassigns
    COMPLETED --> [*]
    CANCELLED --> [*]
```

### State meanings

| State | Meaning | Owner of the next action |
|---|---|---|
| `DRAFT` | Request exists only on the resident's device | Resident |
| `OPEN` | Server accepted the request; nobody is assigned | Manager |
| `ASSIGNED` | A worker owns the job but has not started it | Worker |
| `IN_PROGRESS` | Work has started | Worker |
| `BLOCKED` | Work cannot continue without manager action | Manager |
| `AWAITING_CONFIRMATION` | Worker supplied completion evidence | Resident |
| `COMPLETED` | Resident accepted the result | Nobody; terminal |
| `CANCELLED` | Work was intentionally stopped with a reason | Nobody; terminal |

## Transition rules

- Every server transition creates an immutable status event containing actor,
  time, previous state, new state, and optional reason.
- Assignment and reassignment create separate assignment events even when the
  visible state remains `ASSIGNED`.
- A worker cannot jump directly from `ASSIGNED` to
  `AWAITING_CONFIRMATION`; starting the job must be recorded.
- At least one completion photo is required before a worker can request
  confirmation. Category-specific evidence rules can come later.
- A resident can cancel only an `OPEN` ticket. A manager can cancel work before
  confirmation but must record a reason.
- A resident who rejects the result must record a rework reason. The existing
  assignee remains unless the manager reassigns the ticket.
- Terminal states do not reopen in the MVP. Post-completion complaints create a
  new ticket linked to the previous one.

## Role permissions

| Capability | Resident | Manager | Worker |
|---|:---:|:---:|:---:|
| Create ticket for own unit | Yes | Optional assisted entry | No |
| View ticket | Own tickets | All tickets in managed property | Assigned tickets |
| Set priority | Suggest urgency | Yes | No |
| Assign or reassign worker | No | Yes | No |
| Start assigned work | No | No | Yes |
| Record parts and work notes | No | Read | Yes |
| Add completion evidence | No | Read | Yes |
| Report a blocker | No | Resolve | Yes |
| Cancel | Only while `OPEN` | Before confirmation | No |
| Request rework | While awaiting confirmation | View | No |
| Confirm completion | Yes | No | No |
| Rate completed work | Yes | Read aggregate later | No |
| Change authoritative history | No | No | No |

Security-desk behavior remains outside the role matrix until interviews show
whether it is a distinct role or simply assisted resident entry.

## Offline contract

### Resident

- create and edit a local draft without connectivity;
- submit offline into a visible `QUEUED` synchronization state;
- view cached copies of previously synchronized personal tickets;
- attach photos that upload independently from ticket text.

### Worker

- view downloaded assigned jobs;
- start work, add notes, record parts, report blockers, and submit proof offline;
- see whether each action is queued, synchronizing, synchronized, or failed;
- retry media without repeating a successful ticket transition.

### Manager

- view the most recently cached queue while offline;
- assignment, reprioritization, cancellation, and blocker resolution require a
  connection in the MVP because they are conflict-prone operations.

### Synchronization safety

- each locally created ticket has a stable `client_request_id`;
- each queued mutation has a stable `operation_id`;
- retrying the same identifier must not duplicate tickets or events;
- server records carry a `version` used to reject stale manager updates;
- attachment uploads have their own state and do not repeat text mutations;
- failed synchronization remains visible until resolved or intentionally
  discarded by the user.

## Android screen map

### Shared

- launch and session restoration;
- sign in;
- role selection when a user has multiple roles;
- profile, property context, and synchronization status.

### Resident navigation

- Home: recent requests and prominent report-issue action;
- New request: category, description, urgency suggestion, photo, and access time;
- My requests: status-filtered list;
- Request detail: timeline, assignment, evidence, confirmation, and rating.

### Manager navigation

- Queue: open, overdue, blocked, and active filters;
- Ticket detail: full timeline, resident-safe contact context, and evidence;
- Assignment: eligible worker selection and priority;
- Exception actions: reassign, resolve blocker, or cancel with reason.

### Worker navigation

- My jobs: assigned, active, blocked, and awaiting-sync sections;
- Job detail: issue, location, access window, history, notes, and parts;
- Work update: start, report blocker, or submit completion;
- Evidence capture: before/after photos and upload state.

## Questions for real users

Show users the workflow without teaching them the expected answer:

1. Which state or handoff does not match what happens today?
2. Who actually decides whether work is urgent?
3. Can a resident reject completed work, and what happens next?
4. When is reassignment common, and who is allowed to do it?
5. What must a worker still be able to see or update without internet?
6. Is a completion photo always practical or only for selected categories?
7. Does a manager need this workflow on Android, desktop web, or both?
8. What private information appears in today's messages that should not appear
   in LocalFix?

Record the answer and the user's recent real example. Do not mark a rule as
validated from a hypothetical opinion alone.
