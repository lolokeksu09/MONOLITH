# MONOLITH roadmap

Updated 2026-12-01. **Latest published signed candidate:** [v0.25.1-beta.582](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.25.1-beta.582) (2026-12-01; source `11a8e2e`). [Release CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46621932518) verified permanent signing and published the APK. GitHub reports SHA-256 `ecdb26e554cb0fd587c31ca7c1e5e9e6d31aef0857accbe73b891afce477a691`; artifact bytes have not been independently checked. Physical acceptance remains open. Current Gradle version: `0.25.1-beta`.

## Current implementation plan

**Owner-approved sequence (2026-11-30):** do not mix these phases in the same patch.

| Phase | Scope | Gate |
| --- | --- | --- |
| 1A | Repository status cleanup and lifecycle-aware MVVM foundation; keep existing HOME and storage | Existing behavior and preference keys unchanged; fresh CI |
| 1B | Extract drawer, settings, Orbit and Editorial components; consolidate shared UI and remove proven dead code | Existing Compose tests and native icon guard; no visual redesign |
| 1C | Isolate launcher repository from ViewModel and verify refresh/cancellation contracts | Existing preferences unchanged; regression tests and fresh CI |
| 1D | Centralize navigation transitions and composition-owned state | Preserve nested Back, queries, modal lifetime and saved state; fresh CI |
| 1E | Consolidate shared UI controls and palette | Preserve icon and visual contracts; fresh CI |
| 1F | Inventory tracked sources/resources and existing Lint warnings; remove proven redundant code/config | No speculative deletion; fresh CI and review of evidence |
| 1G | Separate display projections and modal presentation from root UI | Preserve filter identities, dispatcher, dialog actions and existing tests |
| 1H | Remove confirmed unused localized resources and simplify preference editors | All Kotlin and XML references reviewed; existing storage contracts unchanged; fresh CI |
| 2 | Reproduce and fix existing bugs, accessibility and interaction gaps; profile actual device | Exact signed or Preview APK and recorded device results |
| 3 | Evaluate Motorola Launcher mechanisms and independently implement useful features | Owner-approved beta continuation recorded below; no privileged Quickstep/SystemUI replacement; benchmark new algorithms |

Phase 1A merged through [PR #63](https://github.com/lolokeksu09/MONOLITH/pull/63), commit `f77880b1`; [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46434505944) passed unit tests, Lint, Preview identity, icon guard and disposable signing. Physical acceptance remains open.

Phase 1B extracts `DrawerScreen`, `LauncherSettingsScreen`, `OrbitSettingsScreen`, `HiddenAppsScreen`, `MinimalScene`, `EditorialScene`, and `ReferencePhoneLayout` with unchanged icon tile/Orbit bodies. `MonolithScreen` coordinates navigation and dialog state; `ReferenceHome` owns HOME page state and scene transitions. Merged via [PR #64](https://github.com/lolokeksu09/MONOLITH/pull/64), commit `941eab8`. [CI #509](https://github.com/lolokeksu09/MONOLITH/actions/runs/46437061136) passed all required checks; physical acceptance remains open.

Phase 1C introduces `LauncherRepository` and its Android implementation, delegating catalog and existing preference stores without changing their schema. ViewModel retains coroutine ownership, cancellation and stale-history protection. New regression tests cover failed/successful launches, failed refresh and retry, cleared history during refresh, and replacement of a cancelled refresh. Merged via [PR #65](https://github.com/lolokeksu09/MONOLITH/pull/65), commit `329d09d`; [CI #512](https://github.com/lolokeksu09/MONOLITH/actions/runs/46442632287) passed.

Phase 1D introduces `LauncherNavigation`: one composition-owned state holder for routes, search inputs and dialogs, with a Saver for the previous saveable fields. App-action selection remains transient; no preference migration. Five focused regression tests cover route, query and restoration contracts. Merged via [PR #66](https://github.com/lolokeksu09/MONOLITH/pull/66), commit `a2ae688`; [CI #515](https://github.com/lolokeksu09/MONOLITH/actions/runs/46444944372) passed.

Phase 1E merged via [PR #67](https://github.com/lolokeksu09/MONOLITH/pull/67), commit `fe4103d`; [CI #518](https://github.com/lolokeksu09/MONOLITH/actions/runs/46445693909) passed. Shared launcher-owned control buttons, search callbacks and palette preserve existing icon artwork.

Phase 1F removes verified unused imports and retires the consumed PR #60 release exception; normal explicit main-branch release dispatch and signing remain intact. CI prints tracked source/resource/document paths and existing Lint XML findings without another Gradle invocation. Candidates require source and resource-reference review before deletion. Merged via [PR #68](https://github.com/lolokeksu09/MONOLITH/pull/68), commit `b1bd941`; [CI #521](https://github.com/lolokeksu09/MONOLITH/actions/runs/46446938856) inventoried 74 tracked files in the scoped source/resource/document paths and reported 25 warnings.

Phase 1G merged via [PR #69](https://github.com/lolokeksu09/MONOLITH/pull/69), commit `5f9ec3e`; [CI #522](https://github.com/lolokeksu09/MONOLITH/actions/runs/46447451400) passed. `LauncherContent` owns projections, `LauncherDialogs` owns modal presentation, and `MonolithScreen` coordinates navigation and effects.

Phase 1H removes eight Lint-reported unused string IDs from both English and Russian resources after checking the complete inventoried Kotlin/XML source and test paths plus the two files added by PR #69. Four existing preference stores use the existing AndroidX KTX editor with the same asynchronous apply behavior, keys and value formats. Leave SDK/dependency upgrades, backup policy, plurals and bitmap API changes for separate review. Merged via [PR #70](https://github.com/lolokeksu09/MONOLITH/pull/70), commit `cb35716`; [CI #527](https://github.com/lolokeksu09/MONOLITH/actions/runs/46449198440) passed. Lint warnings fell from 25 to 12, including zero unused-resource findings. No claim of physical acceptance.

## Phase 1 closeout and Phase 2 stabilization

### Stabilization progress (2026-11-30)

- PRs #63–#70: lifecycle-aware MVVM/StateFlow, repository boundary, navigation, shared UI and source/resource cleanup; existing data and app identity preserved.
- PRs #71–#76: reset HOME navigation/dialog/search state, reject stale icon cache writes, retain package invalidation during Activity stop/start, resolve Robolectric SDK artifacts through Gradle, disable exit-animation collapse input, and preserve repeated drawer-query result identity.
- PR #77: bounded stable ranking for Orbit and Editorial.
- PR #78: coalesce concurrent identical icon render requests without publishing stale generations.
- PR #79: defer per-frame Orbit reads to layout/graphics layers and preserve interaction thresholds, including reduced motion.
- PR #79 integrated head `4e8b8bd` passed [CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46504616800); merged source `bd37299` has its own [main CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46505371148). The same main revision was published as [v0.25.1-beta.561](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.25.1-beta.561) after [release CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46506304120) passed permanent certificate verification. Device timing remains unmeasured.

Main CI and permanent-signature beta release passed. Owner reported that signed v0.25.1-beta.561 works and explicitly instructed continuation with Motorola-inspired integration (2026-11-30 conversation). This authorizes Phase 3 development and beta delivery after CI, without representing independent or exhaustive hardware acceptance. All unobserved device checklist items remain open; the 1.0 stable gate and measured-performance requirements are unchanged.

Phase 1A–1H are merged. One Gradle app module remains appropriate; source ownership now separates Android entry point, lifecycle state, repository, persisted data, navigation, content projections, dialogs and screen components. Preserve the existing package and icon contract. Remaining Lint findings (8 version advisories, target API, backup rules, plurals, bitmap KTX) are tracked separately; no blanket suppression or unmeasured dependency upgrades.

Phase 2 begins with a source-identified navigation defect: returning HOME could retain the destructive history-confirmation dialog; explicit Settings HOME also retained an obsolete drawer query. Centralize this reset in `LauncherNavigation.returnHome()` without clearing stored history, settings or favorites. Added two state tests and one Compose HOME-event regression; [PR #71](https://github.com/lolokeksu09/MONOLITH/pull/71) is merged and included in the published beta. Physical HOME gestures, TalkBack, install-over, latency and icon rendering still require exact-device evidence. The subsequent owner authorization permits scoped Phase 3 beta work while these measurements remain open.

Phase 1A introduces `LauncherViewModel` and immutable `LauncherUiState` / StateFlow. Activity remains the platform adapter for HOME role, intents, receiver and user messages; Compose keeps local navigation and animation state. Existing SharedPreferences keys remain unchanged. Preserve one Gradle module until a real dependency boundary justifies more. Rust JNI and SQLite belong to later measured and scoped work, not an incidental migration in this refactor.

The historical plans below remain useful as evidence and must not be interpreted as current release status.

[One-handed launch and delivery plan, 2026-11-17](PLAN_ONE_HANDED_2026-11-17.md) defines real code paths and tests, release gates, and explicitly deferred ideas.

## Phase 3 — independent launcher mechanisms

- [PR #81](https://github.com/lolokeksu09/MONOLITH/pull/81): app-published quick actions; merged, CI passed.
- [PR #82](https://github.com/lolokeksu09/MONOLITH/pull/82): opt-in smart search and adaptive Orbit; merged, CI passed.
- [PR #83](https://github.com/lolokeksu09/MONOLITH/pull/83): package batching, scoped cache and drawer warmup; integration CI and review gates apply.
- [PR #84](https://github.com/lolokeksu09/MONOLITH/pull/84): launcher-owned directional gestures; integration CI gate applies.

## Implemented

- Android HOME registration, app catalog, launches, sorting, hiding apps and launcher-only usage history.
- Signed beta releases with pinned certificate verification and no root/network requirement.
- Reference design: AMOLED minimal, animated orbital app cluster and editorial weekday screen.
- 0.12: removed Classic HOME, Dock, folders, widgets and old layout backup UI. Reference home is the only desktop.

## Delivered in 0.13 beta

- Rebuilt the reference-style editorial backdrop with an offline bundled rocky image and precise grayscale layout.
- Redesigned orbit motion, screen transitions, media buttons, accessibility and app shortcuts.
- Added a local favorite selector and ordering for up to 15 apps.

## Delivered in 0.14 beta

- Fixed clipped vertical rails and media text using safe measured layouts.
- Smoothed orbit and scene motion and reduced unnecessary visual weight around icons.

## Delivered in 0.15 beta

- Unified orbit opening/closing motion, synchronized supporting-element fades and softened scene transitions.
- Preloaded orbit icons and gated moving touch targets to avoid first-open pop-in and overlapping taps.
- Improved hint contrast, page-indicator motion, localized accessibility semantics and minute-aligned clock updates.
- Published `v0.15.0-beta.380` from main revision `5897868f`; CI and permanent signing succeeded. Physical-device acceptance remains open in [the checklist](DEVICE_ACCEPTANCE.md).

## Merged in 0.16 / INK (PR #35)

The authoritative scope, REQ-ID registry, decisions and evidence states live in [the 0.16 implementation plan](PLAN_0.16.md). The changes are in `main`; merge is not proof of a signed release or device acceptance:

1. Original / Mono / INK application-icon appearances with native Android 13+ monochrome layers and Original fallback.
2. Rounded launcher-control vectors and density-aware application icon decoding within a bounded cache.
3. Persisted 8 / 12 / 15 orbit densities while preserving favorites, hidden apps and safe touch targets.
4. Simplified editorial copy and a consistent All Apps header, labeled search and two-line names.
5. Honest media status without fake metadata or new permissions; existing HOME setup and stock recovery paths remain.
6. Russian/English resources and focused JVM tests, with physical accessibility and performance checks still open.

## Delivered in 0.17 scope, consolidated into 0.18 (PR #39)

- Debounced nonblank drawer queries; clearing search restores results without the input debounce, and list scroll follows the settled query.
- Added localized HOME page-state semantics, decorative-dot semantics cleanup and Robolectric Compose UI tests.
- Separate draft [PR #36](https://github.com/lolokeksu09/MONOLITH/pull/36) remains open, but its relevant improvements were incorporated into 0.18 by PR #39. Do not merge its old branch just to repeat them.

## Delivered in 0.18 beta (PR #39)

- Removed decorative `MONOLITH / 01/02/03` counters from Minimal HOME, Editorial and All Apps, while retaining Settings/navigation.
- Adjusted upper-left media presentation, made launcher-owned backgrounds true AMOLED black and refined the Editorial rock/typography hierarchy.
- Balanced Orbit arrangements for 1–15 visible apps without changing complete 8/12/15 layouts, favorites or hidden-app exclusion.
- Added independent debug-only `dev.monolith.launcher.preview` app label/package; the signed release remains the original `dev.monolith.launcher`.
- Published signed prerelease `v0.18.0-beta.400` after merging [PR #39](https://github.com/lolokeksu09/MONOLITH/pull/39) and passing [Android CI #400](https://github.com/lolokeksu09/MONOLITH/actions/runs/43060986709). Production signing certificate remained pinned.
- Separate draft [PR #38](https://github.com/lolokeksu09/MONOLITH/pull/38) remains open, but its partial-Orbit geometry changes were integrated through PR #39. Treat it as already incorporated, not additional release scope.
- **Not validated:** signed install-over on an actual device, visual fidelity, real gestures, motion performance, TalkBack and HOME recovery.

## Historical verification priorities (superseded by current implementation sequence)

1. **P0 device reliability:** test the exact `v0.20.0-beta.428` signed APK on Lenovo Legion Y70 / Motorola Android 16; record install-over continuity, app launch, saved data, HOME role and stock-launcher recovery. Follow [device acceptance](DEVICE_ACCEPTANCE.md).
2. **P0 visual reference acceptance:** compare Minimal, Orbit open/close, Editorial and All Apps against the supplied clip on the actual device; record screenshots/short videos and conditions before proposing further code changes.
3. **P1 interaction ergonomics:** investigate one-handed use, drawer search placement and extra Orbit actions; only change behavior if device evidence supports it.
4. **P1 motion/performance:** measure cold-start/icon readiness, interrupted animations, scrolling and reduced-motion behavior. Do not claim FPS improvements without measurements.
5. **P2 product identity:** evaluate usefulness of Editorial and evolve distinctive interaction/typography without replacing real shortcuts with decorative content.

The detailed rationale, scope boundaries and acceptance criteria are in [product direction](PRODUCT_DIRECTION.md). Proposed work above is **not implemented or guaranteed**.

## Delivered in 0.19 interaction beta (PR #41)

[PR #41](https://github.com/lolokeksu09/MONOLITH/pull/41) merged the bounded requirements in [PLAN_0.19.md](PLAN_0.19.md). The [signed 0.19 prerelease](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.19.0-beta.414) passed CI and signing verification; **these delivery checks are not physical acceptance**:

1. Limit Orbit's tap/hold trigger to its actual 48dp center, keeping a centered app reachable and preventing a 304dp invisible touch region from swallowing interaction.
2. Add an explicit optional drawer search position (Top / Bottom), persistent without altering old defaults or saved data; keep IME Search action and safe drawing/IME insets.
3. Return Back through nested Settings or the original drawer entry screen; dismiss app-action sheets before the underlying navigation.
4. Give an empty Editorial shortcut list a real All Apps recovery action.
5. Preserve existing icon appearances, offline operation, hidden apps, favorites, permanent signing identity and original HOME fallback.

0.19 is published as `v0.19.0-beta.414`. On-device install-over, TalkBack, IME, animation, stock HOME recovery and visual comparison remain unchecked. No stable 1.0 claim.

## Delivered in 0.20 responsive interaction beta (PR #43)

[PR #43](https://github.com/lolokeksu09/MONOLITH/pull/43) follows [PRODUCT_DIRECTION.md](PRODUCT_DIRECTION.md) on reliability and responsiveness:

1. Move the drawer's Unicode filtering/sorting onto a cancellable background task.
2. Gate results by exact request identity, especially when an installed app becomes hidden or search/sort changes; show a neutral pending state rather than stale results.
3. Make an empty search easy to recover from through a separately accessible clear action.
4. Allow an expanded Orbit to close by tapping empty background while preserving actual media/icon controls and swipe actions.

This work is tracked by [PLAN_0.20.md](PLAN_0.20.md). **Signed v0.20.0-beta.428 is now published** after successful verification. Physical catalog responsiveness, gestures, TalkBack and HOME recovery remain unchecked.

## Stable release gate

All CI checks plus physical-device behavior, update-signing continuity and a recovery path to stock HOME must pass before 1.0 stable.

## Interaction controls follow-up

See [single-patch plan](PLAN_INTERACTION_CONTROLS.md). Owner deferred visual redesign and requested one final CI for the functional batch. Published beta.582 includes Phase 3A–3D; detailed device acceptance is still open.

## MONOLITH Intelligence

[Local learning implementation plan](PLAN_MONOLITH_INTELLIGENCE.md): one opt-in functional patch; preserve native icon fidelity, HOME layout, settings and signing. Prediction is bounded local statistical scoring; physical quality/latency acceptance remains open.

## Current closeout — post-.582 functional series

- [PR #85](https://github.com/lolokeksu09/MONOLITH/pull/85), merged `7230350`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46627680576) passed: Interaction controls: independent swipe switches, optional haptics and drawer autofocus, Normal/Fast/Off motion.
- [PR #86](https://github.com/lolokeksu09/MONOLITH/pull/86), merged `0794aab`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46628848925) passed: Prepared search index and bounded 8/4/2 MiB icon LRU.
- [PR #87](https://github.com/lolokeksu09/MONOLITH/pull/87), merged `f1a493c`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46629843564) passed: Opt-in local Intelligence: time context, sequence prediction, personalized smart search.
- [PR #88](https://github.com/lolokeksu09/MONOLITH/pull/88), merged `e5174bb`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46631315479) passed: Optional letter navigation, last-app reopen, prediction-aware icon warming; corrected test syntax.
- [PR #89](https://github.com/lolokeksu09/MONOLITH/pull/89), merged `7c72afb`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46633014231) passed: Smart Shortcuts: repeated current app-published actions ranked by local usage.
- [PR #91](https://github.com/lolokeksu09/MONOLITH/pull/91), merged `3221505`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46633950905) passed: Pause-only catalog reuse, deferred speculative drawer work, lazy shortcut service.
- [PR #93](https://github.com/lolokeksu09/MONOLITH/pull/93), merged `400b819`, [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46635317556) passed: Keyed Orbit icon slots, drag preview isolation, exact icon-cache hits, lifecycle-aware clock.

All seven functional batches are merged and their exact PR checks passed. Stabilization candidate and fresh integrated main CI precede explicit signed beta dispatch. No newer APK is claimed until publication and signer verification. Then run [device acceptance](DEVICE_ACCEPTANCE.md), comparing the exact installed builds under matching settings. Do not equate green CI with physical acceptance. Premium redesign remains owner-deferred; no expansion of scope.
