# MONOLITH 0.25.1 beta — Intelligence and responsiveness

Release notes for the next signed beta build after [v0.25.1-beta.582](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.25.1-beta.582). These describe merged changes and the stabilization candidate; the signed release workflow determines actual publication and version. Production application ID `dev.monolith.launcher` and pinned signing certificate unchanged.

## Changes since beta.582

- [PR #85](https://github.com/lolokeksu09/MONOLITH/pull/85), merged `7230350`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46627680576) passed: Interaction controls: independent swipe switches, optional haptics and drawer autofocus, Normal/Fast/Off motion.
- [PR #86](https://github.com/lolokeksu09/MONOLITH/pull/86), merged `0794aab`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46628848925) passed: Prepared search index and bounded 8/4/2 MiB icon LRU.
- [PR #87](https://github.com/lolokeksu09/MONOLITH/pull/87), merged `f1a493c`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46629843564) passed: Opt-in local Intelligence: time context, sequence prediction, personalized smart search.
- [PR #88](https://github.com/lolokeksu09/MONOLITH/pull/88), merged `e5174bb`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46631315479) passed: Optional letter navigation, last-app reopen, prediction-aware icon warming; corrected test syntax.
- [PR #89](https://github.com/lolokeksu09/MONOLITH/pull/89), merged `7c72afb`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46633014231) passed: Smart Shortcuts: repeated current app-published actions ranked by local usage.
- [PR #91](https://github.com/lolokeksu09/MONOLITH/pull/91), merged `3221505`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46633950905) passed: Pause-only catalog reuse, deferred speculative drawer work, lazy shortcut service.
- [PR #93](https://github.com/lolokeksu09/MONOLITH/pull/93), merged `400b819`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46635317556) passed: Keyed Orbit icon slots, drag preview isolation, exact icon-cache hits, lifecycle-aware clock.
- Stabilization: dismiss an action sheet when its selected app is hidden or removed; refresh shortcut candidates on relevant package invalidation. Final integration CI required.

## Previously published beta.582

- #81: app-published quick actions via Android LauncherApps, only with HOME host permission.
- #82: opt-in smart search (transliteration, initials, keyboard layout correction) and adaptive Orbit. Alias-only matches still require explicit tap.
- #83: package-scoped catalog and icon invalidation, bounded foreground icon warming.
- #84: directional HOME gestures with deliberate thresholds, preserving native artwork.
- [v0.25.1-beta.582](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.25.1-beta.582) (2026-12-01; source `11a8e2e`). [Release CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46621932518) verified permanent signing and published the APK. GitHub reports SHA-256 `ecdb26e554cb0fd587c31ca7c1e5e9e6d31aef0857accbe73b891afce477a691`; artifact bytes have not been independently checked.

## Compatibility and controls

- Intelligence is off by default. Local learning stores at most 128 events in a 30-day scoring window, including optional shortcut IDs. Disable or clear history to remove learning data. No network, usage access, new permissions or automatic action execution.
- Existing favorites, hidden apps, launcher identity and saved preferences remain compatible. Optional quick navigation, autofocus, haptics and motion settings. Native Original app artwork and established sizes retained; MONO/INK remain explicit choices. No premium redesign.
- Adaptive cache limits retained bitmaps, not total process memory; performance gains have not been measured on the target device.
- This is a beta, not 1.0 stable. Production install-over only with the same signer; never uninstall to update. Keep stock HOME installed. [Physical acceptance checklist](DEVICE_ACCEPTANCE.md) remains open.

## Verification

The seven merged PRs above passed Android unit/Compose tests, Lint, debug build, icon guard, Preview identity and disposable signing. #93 Lint reported 12 warnings, no errors. New integration verification and explicit permanent signing are separate gates. The actual published version, commit and APK digest must be checked after release. Physical gestures, actual Android shortcuts, update retention, performance and energy remain unverified.
