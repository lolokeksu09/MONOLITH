# Phase 3D — directional HOME gesture arbitration

Independent launcher-owned interaction; not an integration with privileged Motorola Quickstep or SystemUI. No hidden APIs, accessibility service, permissions, system navigation changes, or icon redesign.

- Preserve existing left/right page changes and swipe-up app drawer, with dp thresholds.
- Lock direction after clear movement (24 dp); require the same dominant direction at release. Reject reversals, ambiguous diagonals and short gestures.
- Swipe down on expanded Orbit collapses it, or returns Editorial to Minimal; no action on collapsed Minimal. Existing Back/buttons remain accessible.
- Preserve child long-press gesture ownership through existing Compose drag detector; use latest drawer callback and reset on cancellation.
- Five pure gesture regression tests. Existing Compose interactions and exact-head CI must pass. Physical touch arbitration, OEM system gesture animation and latency remain unverified. No pre-fix run or privileged-transition claim.
