# Stage 2 · Session 3 - Durable Photo Evidence

**Status:** Implementation checkpoint complete

**Date:** 2026-08-07

## Outcome

Let a resident attach one useful photo to an unfinished maintenance request,
keep access to it across restarts, and carry its reference into the locally
created request without requesting access to the resident's whole gallery.

## Implemented

- Android Photo Picker launched from the Compose request form;
- image-only selection with no `READ_MEDIA_IMAGES` permission;
- Play-services Photo Picker backport request for supported older devices;
- persisted read access for the selected `content://` URI;
- selected-image preview rendered with Coil;
- explicit Replace and Remove controls;
- old URI permission released when a photo is replaced, removed, or discarded;
- optional `photoUri` added to UI, saved-draft, database, and request models;
- photo changes autosaved through the existing draft repository;
- database version raised from 1 to 2;
- manual migration that adds a nullable photo column without deleting drafts;
- photo URI carried into new requests created by the sample repository;
- serialization runtime aligned for Room's migration test infrastructure.

## Photo path

The Compose screen launches `PickVisualMedia` with `ImageOnly`. Android returns
one `content://` URI and grants LocalFix access only to that selected item.
LocalFix takes a persistable read grant, passes the URI string to
`ResidentViewModel`, and autosaves it through the same repository path as the
other draft fields.

Coil reads the URI through Android's content resolver and renders a cropped
preview. Replacing or removing the photo releases the permission that LocalFix
no longer needs. Going back keeps both the URI and permission because the draft
still exists.

## Database migration

Database version 1 had no photo column. Version 2 adds nullable `photoUri` text.
Making it nullable means every existing draft remains valid and receives
`photoUri = null`. `MIGRATION_1_2` performs the exact `ALTER TABLE` operation,
and `DefaultAppContainer` registers that migration when opening `localfix.db`.

## Verification

- nine resident ViewModel unit tests passed;
- debug and Android test APKs assembled successfully;
- Android lint completed successfully;
- both Room schema versions are exported;
- all five instrumentation tests passed on `Medium_Phone_API_36.1`;
- migration test created a real version 1 database, preserved its draft, added
  the new column, and validated the result against schema version 2;
- database reopen test restored the saved photo URI;
- Compose test verified the preview and Remove action;
- full resident request journey still passed;
- real system Photo Picker selection and Coil preview were visually inspected.

## Current boundary

LocalFix supports one resident-selected photo reference. It does not yet copy,
compress, upload, or synchronize image bytes. Submitted requests still use the
in-memory sample repository, so the request and its photo reference are not yet
durable after a complete app restart.

## Next checkpoint

Stage 2 · Session 4 should add a resident request-detail destination so a newly
created or existing ticket can show its description, status, access preference,
and attached photo from the request list.
