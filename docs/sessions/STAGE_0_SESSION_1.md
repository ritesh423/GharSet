# Stage 0 · Session 1 - Product Definition and Repository Baseline

**Status:** Implementation checkpoint complete

**Date:** 2026-08-04

## Outcome

Turn an empty repository and a planning PDF into a versioned product baseline
that can guide implementation and teaching sessions.

## Added

- a repository README with the product workflow and current status;
- a product brief with roles, MVP boundaries, assumptions, research questions,
  success measures, and open decisions;
- a staged delivery roadmap with exit criteria;
- an initial visual direction built around replaceable design tokens;
- a learning log that records familiar, partial, and new concepts.

## Decisions

- Android is the only mobile platform in the initial roadmap.
- LocalFix begins as an internal property-maintenance workflow, not a public
  services marketplace.
- The first demonstrable scenario is a leaking-tap ticket moving through the
  resident, manager, and worker workflow.
- Offline behavior is a core worker requirement, not a later polish item.
- Payments are optional until the internal job workflow works reliably.
- UI colors and typography will be centralized so the theme can change safely.

## Still open

- first pilot property type;
- manager surface: Android, web, or both;
- exact ticket transitions and permission rules;
- offline data required by each role;
- real interview findings.

## Next checkpoint

Stage 0 · Session 2 should incorporate initial user evidence and turn the
primary journey into an agreed workflow. If interviews cannot happen before
the next build session, Stage 1 may begin with clearly labeled assumptions,
but those assumptions must remain easy to revise.
