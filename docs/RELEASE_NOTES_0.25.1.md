# MONOLITH 0.25.1 beta — Reliability, Performance & Adaptive Search 2.0

This file describes the next signed beta when published by the main release workflow. The previous published baseline is [v0.25.1-beta.611](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.25.1-beta.611), source `37e1a6e`, [release CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46643889354). GitHub reports baseline APK SHA-256 `b0f1ee3a8bddce33f4f4c2d167d8b7bd219306bd8475f425014d75d623d01d18`, not the digest of the new candidate.

## Changes since beta.611

- Reliability: refresh app-published shortcuts on resumed lifecycle and package revision. Preserve preceding visible-event session boundaries without storing a hidden app's identity, action ID or launch timestamp. Distinguish Cyrillic й from и; preserve accent and keyboard-layout tolerance. Read valid hidden IDs even beyond the former 2048-entry read limit.
- Performance: reuse current alphabetical/installation drawer result on usage-only changes, keep latest-app navigation current. Respond to process memory trim signals; background reductions never enlarge a reduced cache. Bound package-generation metadata at 512 distinct changed packages per epoch, with a safe full invalidation on overflow.
- Adaptive Search 2.0: when both smart search and Intelligence are enabled, learn repeated successful search-result selections in the same bounded local history (128 events, 30 days). Two selections required, +2 per selection capped at +12; existing relevance tiers remain authoritative. No search text or hash, no change to unfiltered sort, Orbit or shortcut ranking. Disable Intelligence or clear history to remove learned events.
- Architecture: isolate shortcut refresh/ranking in its own composition scope; correctly pluralize application count in Russian and English; equivalent bitmap allocation via Core KTX.
- Privacy: explicitly exclude launcher files/preferences from Android system backup and device-transfer rules, preserving the existing no-backup policy. Some OEM transfers previously ignored allowBackup=false; this tightens the intended policy. Normal same-package signed install-over retains local data. No user-data deletion or migration.

## Compatibility and gates

Production ID `dev.monolith.launcher`, original native app artwork, legacy preference keys, permanent certificate and existing HOME recovery are retained. No new dependencies, permissions, premium redesign or privileged platform integration. SDK and library update notices remain for a separately tested compatibility upgrade; no Lint suppressions.

Merged batches #97–#99 passed their PR checks. See [changelog](CHANGELOG.md), [audit #96](https://github.com/lolokeksu09/MONOLITH/issues/96), and [architecture audit](AUDIT_RELIABILITY_ARCHITECTURE.md). Final release workflow must pass tests, Lint, native icon guard, Preview identity and permanent signer verification before publishing. Actual physical acceptance and measured CPU/RAM/frame timing remain open. Install over existing signed MONOLITH without uninstalling; keep stock launcher available.
