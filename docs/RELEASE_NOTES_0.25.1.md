# MONOLITH 0.25.1 beta — Intelligence, interaction and performance

This describes the next signed beta build when published by the main release workflow. The previously published beta is [v0.25.1-beta.582](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.25.1-beta.582) (source `11a8e2e`, [release CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46621932518)). Its APK digest reported by GitHub is `ecdb26e554cb0fd587c31ca7c1e5e9e6d31aef0857accbe73b891afce477a691`. This is not a digest of the new candidate.

## Changes since beta.582

- Interaction: optional Orbit haptics, drawer auto-focus, independent HOME/header swipe switches, normal/fast/off motion.
- Search: reuse prepared normalized label/package fields; preserve literal result relevance and explicit action for alias-only matches.
- Memory: adaptive retained icon LRU of 8/4/2 MiB; speculative warming stops under reduced budget. No claim about total process RAM.
- MONOLITH Intelligence: opt-in local time and sequence predictions, pinned-first Orbit and search personalization within relevance tiers. At most 128 learned events in a 30-day scoring window; clear on disable or clear history.
- Quick drawer navigation: jump by letter in alphabetical sorts, reopen last visible app; warm up to six icon candidates including up to three predictions. No app process prelaunch.
- Smart Shortcuts: rank currently available Android app-published actions by repeated local use, time and recency; at most four displayed actions. No invented or automatic actions.
- Startup: reuse ready/in-flight catalog on pause-only resume, retain recovery on STOPPED/cold start/role changes; defer speculative HOME projection and resolve shortcut service lazily.
- Frames: keyed Orbit icon slots, drag-preview restart scope, exact bitmap-cache hits, identity-safe icon results and RESUMED-only clock updates.
- Stabilization: dismiss the app-action sheet when its target is hidden or no longer installed; use current app metadata.

## Compatibility and controls

Production ID `dev.monolith.launcher`, existing signing certificate and all legacy preference keys are preserved. No new permissions or network access; no premium redesign, changes to native icons or replacement of Android HOME/Recents mechanisms. New optional behaviors can be configured in Settings. Intelligence is disabled by default; enabling it learns only successful actions launched through MONOLITH. Disabling it removes learned events but retains aggregate launch statistics.

## Verification

The constituent patches #85–#93 passed their PR checks; see [changelog](CHANGELOG.md) for exact evidence. The signed release workflow must pass tests, Lint, native-icon guard, disposable signing and permanent certificate verification before publication. No device performance improvement or exhaustive physical acceptance is claimed. Follow [device acceptance](DEVICE_ACCEPTANCE.md) and [combined beta verification](QA_INTELLIGENCE_BETA.md).

Install over the existing permanently signed production APK without uninstalling. Keep the stock launcher installed and available. Preview has a separate package ID and is not a production update. This is a beta, not 1.0 stable.
