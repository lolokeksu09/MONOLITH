# MONOLITH 0.25.1 beta — architecture, stability and interaction

**Published beta `v0.25.1-beta.561`** updates `v0.25.1-beta.497`. Release CI verified the existing pinned permanent certificate. Android application ID: `dev.monolith.launcher`.

## Changes after the previously published 0.25.1-beta.497

- PRs #63–#70: lifecycle-aware MVVM/StateFlow, repository boundary, navigation, shared UI and source/resource cleanup; existing data and app identity preserved.
- PRs #71–#76: reset HOME navigation/dialog/search state, reject stale icon cache writes, retain package invalidation during Activity stop/start, resolve Robolectric SDK artifacts through Gradle, disable exit-animation collapse input, and preserve repeated drawer-query result identity.
- PR #77: bounded stable ranking for Orbit and Editorial.
- PR #78: coalesce concurrent identical icon render requests without publishing stale generations.
- PR #79: defer per-frame Orbit reads to layout/graphics layers and preserve interaction thresholds, including reduced motion.
- PR #79 integrated head `4e8b8bd` passed [CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46504616800); merged source `bd37299` has its own [main CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46505371148). The same main revision was published as [v0.25.1-beta.561](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.25.1-beta.561) after [release CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46506304120) passed permanent certificate verification. Device timing remains unmeasured.

## Earlier visual refinements retained
- **INK icon rendering:** nearly transparent native monochrome icons fall back to their untouched original activity icon; visible monochrome alpha masks are tinted consistently.
- **Settings search toggle:** tapping the entire settings row, including its label, toggles app-drawer search. Search-position options stay available when search is enabled.

## Improved
- **All Apps:** compact one-line title, less duplicated header decoration, and a search field with one accessible label. Search placement (Top or Bottom), sorting and existing keyboard Search behavior are retained.
- **Minimal HOME / Orbit:** higher-contrast central control (approximately 34dp visible ring inside the unchanged 48dp touch target), more legible caption and clearer TalkBack Button semantics for opening and collapsing Orbit.
- **Settings:** fewer redundant helper paragraphs and clearer Russian "На главный экран" navigation label.

## Preserved
- Application-owned icons remain unchanged in **Original** mode and for valid artwork. MONO and opt-in INK modes remain selectable, with saved choices intact.
- Existing favorites, hidden apps, search/sort preferences, gestures, app IDs, local data and Android HOME-role selection are unchanged.
- The Preview build remains `dev.monolith.launcher.preview` and **is not** a production update. The published release APK is the actual signed `dev.monolith.launcher` build.

## Verification and outstanding limitations
- Historical visual integration PR #60 passed Android CI [#44055318432](https://github.com/lolokeksu09/MONOLITH/actions/runs/44055318432): unit/Compose tests, Android Lint, icon-fidelity guard, Preview identity, Debug APK and disposable-key smoke signing.
- [Release CI #561](https://github.com/lolokeksu09/MONOLITH/actions/runs/46506304120) verified the pinned permanent certificate SHA-256 and published the signed APK. The release description at the immutable source revision predates this documentation update; this file records the actual delivered scope.
- **No physical Lenovo validation has been completed** for the combined build. INK visual fidelity for "Диск", interaction with TalkBack, Orbit drag/swipe arbitration, typography, animation smoothness and retained preferences after install-over remain to be checked.
- This is **not a stable release**. Keep the stock launcher installed. **Install over** the currently signed MONOLITH to retain its app data; do not uninstall the old version first.

See [combined Lenovo QA checklist](QA_COMBINED_PREVIEW_2026-11-17.md) and [device acceptance](DEVICE_ACCEPTANCE.md).

## Next beta candidate — Phase 3A–3B

- App-published quick actions in long-press menu when MONOLITH holds HOME role; no proprietary Motorola code.
- Opt-in smart search with transliteration, initials and keyboard layout correction; alias-only matches require explicit tap.
- Opt-in adaptive Orbit, retaining pins and hidden-app exclusions.
- Later optimization and gesture PRs are not release claims until merged and included in a verified signed build. Detailed hardware checks remain open.

## Next candidate — interaction controls

Opt-in Orbit haptics and drawer search focus, independent swipe toggles, normal/fast/off HOME and Orbit motion. Not included in published beta.582; final CI and device acceptance required.

## Next candidate — search preparation and memory budget

Reuse prepared smart-search label fields for a catalog; retain literal matching and ranking semantics. Bound icon cache to 8/4/2 MiB according to memory state and lifecycle; suppress speculative warming when reduced. Device measurements pending; no speedup claimed.

## Next candidate — MONOLITH Intelligence

Opt-in local time-of-day and recent sequence recommendations, pinned-first Orbit and smart-search ranking within each matching tier. Maximum 128 learned events in a 30-day scoring window, prune on read/resume/record, clear on disable or clear launch history. No network, usage access or search-query logging. Prediction is a heuristic, not a trained neural model.

## Next candidate — quick navigation and prediction-aware icon warming

Optional drawer navigation for current alphabetical groups and latest visible launcher-local app. Reuse Intelligence scores for up to three of six warmup entries; no app process prelaunch. Recompute new-event scores against the current clock and avoid resetting an unfiltered drawer on a score-only change. Final CI and physical acceptance pending.

## Next candidate — Smart Shortcuts

Opt-in Intelligence also learns successful app-published shortcut IDs in the existing bounded local event log. Re-rank currently available shortcuts by repeated launches, current time bucket and recency; keep up to four visible actions. Missing/disabled shortcuts are never synthesized. Existing history clear/disable removes learned IDs. No additional permission, network, automatic action or UI redesign. Final CI and physical shortcut acceptance pending.

## Next candidate — startup work scheduling

Reuse a completed catalog or in-flight scan on pause-only resume; retain full recovery after actual Activity stop, cold start, HOME-role change and explicit retry. Defer speculative drawer projection to the first HOME frame, compute immediately when opened and skip in settings. Resolve shortcut host service lazily. Actual cold/warm timing is not yet measured.

## Next candidate — frame work isolation

Independent keyed Orbit icon slots and drag-preview restart scope; cache hits reused directly and obsolete bitmap requests cannot carry old artwork into a new identity/style/generation. Existing geometry, motion and native icon sizes unchanged. Clock runs only while RESUMED, formatter reuse. Source-based optimization; physical frame timing and recomposition counts remain unmeasured.
