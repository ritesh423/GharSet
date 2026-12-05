# Product brief

## Product statement

LocalFix helps a small property team receive, assign, complete, and verify
maintenance work even when workers have unreliable connectivity.

The first pilot context is one apartment property.

## Problem

Maintenance complaints are commonly spread across phone calls, messaging
groups, paper registers, and verbal handoffs. This creates four recurring
failures:

- residents cannot see who owns a request or when it will be resolved;
- workers receive incomplete or changing information;
- managers cannot reliably identify delays or repeat problems;
- completion evidence, parts, and payment are disconnected from the request.

## Initial users

### Resident or tenant

Reports a problem, supplies access details, follows progress, confirms the
result, and rates the work.

### Property or hostel manager

Triages requests, sets priority, assigns workers, watches service targets, and
handles exceptions.

### Maintenance worker or vendor

Reviews assigned work, updates status, records parts, and captures before/after
evidence while online or offline.

### Security desk staff

May submit or route a complaint on behalf of a resident. This role must be
validated before it becomes a separate application experience.

## Primary journey

The first end-to-end demonstration will use one deliberately narrow scenario:

> A resident reports a leaking tap with a photo and preferred access time. A
> manager assigns a plumber. The plumber views and updates the job while
> offline, reconnects, uploads completion evidence, and the resident confirms
> the repair.

## MVP capabilities

### Required

- resident ticket creation with category, photo, urgency, and access time;
- manager queue with priority, assignment, target time, and status history;
- worker job list and safe offline status updates;
- before/after evidence and parts-used recording;
- resident completion confirmation and rating;
- role-based authorization and an auditable status history;
- visible error, retry, empty, loading, and offline states.

### Add only after the primary journey works

- FCM notifications;
- Razorpay Test Mode for chargeable work;
- manager reporting for overdue work, repeat faults, and worker load.

### Explicitly outside the first release

- a public marketplace of nearby professionals;
- recurring preventive-maintenance scheduling;
- spare-parts inventory management;
- vendor quotation comparison;
- voice-to-ticket entry;
- unnecessary sharing of resident phone numbers.

## Workflow assumptions to validate

These are assumptions, not product facts:

1. A manager normally assigns every ticket to one worker.
2. `OPEN -> ASSIGNED -> IN_PROGRESS -> COMPLETED -> CONFIRMED` is a useful
   baseline status flow.
3. Urgent tickets need a target response time as well as a target completion
   time.
4. Workers can capture a photo on their own Android phone.
5. A resident, not only a manager, can confirm that work is finished.
6. One Android application can initially expose different role-based modes.

The current testable interpretation of these assumptions is documented in
[`WORKFLOW.md`](WORKFLOW.md). It remains a hypothesis until supported or
changed by research evidence.

## Stage 0 research plan

Speak with 5-8 people across at least three roles. Aim for:

- 2-3 residents or tenants;
- 1-2 property or hostel managers;
- 2 maintenance workers or vendors;
- optionally 1 security-desk staff member.

Ask for a recent real example instead of asking whether they like the idea:

1. Tell me about the last maintenance complaint you handled.
2. Where was it first recorded, and where did its information move afterward?
3. Which important details were missing?
4. Who decided its urgency and who assigned it?
5. How did each person know the current status?
6. What happens when a worker has poor connectivity?
7. What evidence is required before closing or paying for the work?
8. What information should another role never be allowed to see?

Record anonymized observations, not names or phone numbers.

## Initial success measures

- median time from report to assignment;
- median time from report to resolution;
- overdue ticket rate;
- first-time fix rate;
- offline synchronization success rate;
- resident confirmation rate.

No portfolio claim will use a number until we have measured it.

## Open product decisions

- Does the manager eventually need a web interface in addition to the initial
  role-aware Android experience?
- Can a worker belong to multiple properties?
- Which categories should override the initial completion-photo rule?
- How long may a resident wait before confirming or requesting rework?
- Should completed tickets ever reopen, or should follow-up work always create
  a linked ticket?
