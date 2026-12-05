# Technical contract v0

**Pilot context:** One apartment property

**Status:** Executable workflow implemented; API and database not implemented

This contract connects the product workflow to the code we will build. The
current executable source of truth for ticket transitions is
`backend/app/domain/ticket_workflow.py`.

## Core records

| Record | Purpose | Important fields |
|---|---|---|
| Property | Apartment being maintained | id, name, address |
| Unit | Flat or shared property area | id, property_id, label |
| User | Signed-in person | id, display_name |
| Membership | User's role inside a property | user_id, property_id, role |
| Ticket | Current maintenance request | id, unit_id, status, priority, version |
| Assignment | Worker ownership history | ticket_id, worker_id, assigned_at |
| StatusEvent | Immutable workflow history | ticket_id, action, from, to, actor, time |
| Attachment | Issue or completion evidence | ticket_id, object_key, upload_state |
| PartUsage | Material recorded by a worker | ticket_id, name, quantity |
| Rating | Resident feedback | ticket_id, score, comment |

## First API surface

The exact HTTP shapes will be implemented with FastAPI later.

| Method and path | Purpose |
|---|---|
| `POST /tickets` | Submit a resident draft and create an `OPEN` ticket |
| `GET /tickets` | List only tickets visible to the active membership |
| `GET /tickets/{ticket_id}` | Return ticket detail and allowed actions |
| `POST /tickets/{ticket_id}/transitions` | Request assign, start, block, proof, confirm, rework, or cancel |
| `POST /attachments/presign` | Request a secure media-upload destination |
| `GET /workers` | List workers eligible for manager assignment |

## Transition request

Every state-changing request will eventually carry:

```json
{
  "operation_id": "generated-on-the-device",
  "expected_version": 3,
  "action": "start",
  "reason": null
}
```

- `operation_id` makes a retry safe.
- `expected_version` detects an outdated edit.
- `action` is checked by `ticket_workflow.transition`.
- action-specific fields such as worker ID or proof attachment IDs will be
  validated by the command handler.

## Error contract

| HTTP status | Code | Meaning |
|---:|---|---|
| 400 | `validation_error` | Required request data is missing or malformed |
| 403 | `permission_denied` | The signed-in role cannot perform the action |
| 404 | `ticket_not_found` | No visible ticket matches the identifier |
| 409 | `transition_not_allowed` | The action does not fit the current state |
| 409 | `version_conflict` | Another update changed the ticket first |
| 422 | `proof_required` | Completion was requested without required evidence |

The API should avoid revealing whether a hidden ticket exists. A user asking
for another apartment's ticket receives the same not-found response as an
unknown identifier.

## Transaction boundary

A successful ticket command must save these together:

1. the new ticket status and version;
2. the immutable status event;
3. an assignment change when relevant;
4. the accepted operation ID.

If any one write fails, all four are rolled back. This prevents a ticket from
changing state without a matching history event.
