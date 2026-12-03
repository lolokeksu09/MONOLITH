# Changelog

## v0.25.1-beta.624 — Reliability & Performance (2026-12-03)

[Release and verification](RELEASE_NOTES_0.25.1.md)

- [#97](https://github.com/lolokeksu09/MONOLITH/pull/97): shortcut freshness, session boundaries, Cyrillic search, large hidden lists; [CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46647079042).
- [#98](https://github.com/lolokeksu09/MONOLITH/pull/98): stable drawer projection and process memory pressure; [CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46679768420).
- [#99](https://github.com/lolokeksu09/MONOLITH/pull/99): opt-in repeated smart-search selection scoring; [CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46682291206).
- [#100](https://github.com/lolokeksu09/MONOLITH/pull/100) isolated shortcut handling, corrected RU/EN plurals and backup rules, and updated bitmap allocation.

## v0.25.1-beta.611 — Intelligence and performance (2026-12-01)

All seven functional batches below and stabilization #95 are published in [beta.611](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.25.1-beta.611), source `37e1a6e`, [release CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46643889354). Permanent certificate verification and publication passed. Device acceptance remains open.

| PR | Scope | Passing CI |
| --- | --- | --- |
| #85 | Gesture switches, haptics, drawer focus, motion settings | [46627680576](https://github.com/lolokeksu09/MONOLITH/actions/runs/46627680576) |
| #86 | Prepared smart search index and adaptive icon cache | [46628848925](https://github.com/lolokeksu09/MONOLITH/actions/runs/46628848925) |
| #87 | Opt-in Intelligence, time/session predictions and personalized search | [46629843564](https://github.com/lolokeksu09/MONOLITH/actions/runs/46629843564) |
| #88 | Optional letter jumps, reopen last visible app, predicted icon warming | [46631315479](https://github.com/lolokeksu09/MONOLITH/actions/runs/46631315479) |
| #89 | Smart Shortcuts in existing app-action sheet | [46633014231](https://github.com/lolokeksu09/MONOLITH/actions/runs/46633014231) |
| #91 | Resume scan reuse, deferred drawer projection, lazy shortcut service | [46633950905](https://github.com/lolokeksu09/MONOLITH/actions/runs/46633950905) |
| #93 | Keyed Orbit slots, drag preview isolation, lifecycle clock and bitmap identity | [46635317556](https://github.com/lolokeksu09/MONOLITH/actions/runs/46635317556) |

Stabilization #95: dismiss obsolete app-action sheets on hidden/removal changes; rebind metadata to current catalog. Combined preference/history and shortcut UI regressions. [PR CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46636638756) and release CI passed; physical acceptance remains open.

## v0.25.1-beta.582 — Motorola-inspired independent features (2026-12-01)

- PR #81: Android app-published shortcuts via LauncherApps; explicit long-press action.
- PR #82: opt-in smart search and adaptive Orbit.
- PR #83: targeted package/icon invalidation and bounded foreground icon warming.
- PR #84: directional HOME gestures with deliberate direction locking.
- Published [signed beta.582](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.25.1-beta.582), source `11a8e2e`, [release CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46621932518). Permanent signing and publication succeeded. Device acceptance remains open.

## v0.25.1-beta.561 — architecture and stabilization (2026-11-30)

- PRs #63–#70: lifecycle-aware MVVM/StateFlow, repository boundary, navigation, shared UI and source/resource cleanup; existing data and app identity preserved.
- PRs #71–#76: reset HOME navigation/dialog/search state, reject stale icon cache writes, retain package invalidation during Activity stop/start, resolve Robolectric SDK artifacts through Gradle, disable exit-animation collapse input, and preserve repeated drawer-query result identity.
- PR #77: bounded stable ranking for Orbit and Editorial.
- PR #78: coalesce concurrent identical icon render requests without publishing stale generations.
- PR #79: defer per-frame Orbit reads to layout/graphics layers and preserve interaction thresholds, including reduced motion.
- PR #79 integrated head `4e8b8bd` passed [CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46504616800); merged source `bd37299` has its own [main CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46505371148). The same main revision was published as [v0.25.1-beta.561](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.25.1-beta.561) after [release CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46506304120) passed permanent certificate verification. Device timing remains unmeasured.

## v0.25.1-beta — combined visual polish release

- Release integration PR #60: approved INK transparency fallback, compact App Drawer, accessible full-row Settings search switch, improved Orbit trigger contrast and screen-reader semantics.
- No native app icon artwork, stored preference keys, package ID, existing HOME role handling or signing certificate change. Lenovo physical acceptance remains open; this is a beta and not a stable-device validation claim.

## Unreleased — Orbit trigger clarity and accessibility

- Increase the **visible** collapsed Orbit ring from roughly 24dp to 34dp within its existing 42dp canvas. Improve its contrast and the caption's readability while preserving the exact 48dp touch target, application icon artwork, expansion geometry and gestures.
- Expose the collapsed trigger as an explicit accessible Button with a localized action and collapsed state; expose the expanded Collapse control as an accessible Button with expanded state. Preserve its existing normal-tap and hold/drag behaviors.
- Add Compose tests for button-role semantics, unchanged touch bounds, opening and collapsing Orbit. Physical Lenovo visual and gesture review remains open.


## Unreleased — Settings interaction and clarity

- Make the entire search-bar preference row a 56dp accessible Switch control. Tapping the label and the switch now uses the same handler and updates dependent Top/Bottom settings immediately.
- Remove two redundant always-visible helper paragraphs beneath Orbit density and search position without changing the saved selection or its available options.
- Move the existing Back Home action into a quieter footer without a misleading chevron, and clarify its Russian label as «На главный экран».
- Add Compose regressions for touch/semantics, dependent-setting visibility, and HOME return; keep original app icons, screen navigation, sorting choices, signing and persistence unchanged.

## Unreleased — compact All Apps hierarchy

- Reclaim vertical space in All Apps by replacing the stacked MONOLITH subtitle/title with a single-line 25sp title and removing its redundant divider. Preserve 48dp Back/Settings hit targets and the existing sort controls.
- Make the search field a single-line placeholder with an explicit accessible search name, retaining the Search IME action and both Top/Bottom placement preferences.
- Add Compose regressions for the compact header, accessible input, filtered results, Back-to-HOME and Bottom search. Application icon assets, sizes, grid sorting and HOME gestures are unchanged.


## Unreleased — 0.25.1 INK icon resilience / HOME-role investigation

- Do not cache a nearly transparent Android adaptive-icon monochrome layer as a visible INK icon. For broken/empty INK layers only, fall back to the unmodified source activity icon, as already done when no monochrome layer exists. ORIGINAL and MONO, drawing dimensions, touch targets and existing preferences remain unchanged.
- Apply the existing INK off-white tint deterministically to monochrome alpha masks (preserving their opacity), rather than depending on a saveLayer paint color filter.
- Add Robolectric bitmap tests for empty, barely visible, valid monochrome and missing-layer cases. Lenovo screenshots for affected app icons and actual HOME-role status are still required.


## 0.25.0-beta candidate — handheld hierarchy and one-handed launcher improvements (PR #54)

- Assert manifest package identity from actual built APKs in CI: `dev.monolith.launcher.preview` for Debug Preview and `dev.monolith.launcher` for disposable-key release smoke build, in addition to pinned-certificate check in the production-only release workflow.

- Move PackageManager catalog enumeration **and** local launch-history reads off the HOME UI thread; reject older refresh snapshots after a successful launch or history clear without changing persistence format.
- Add Robolectric tests for real history persistence and refresh-version conflicts; introduce an opt-in, non-destructive ADB evidence collector (warm launch, HOME role identity, frame stats) for P5 Lenovo acceptance. Physical checks remain open.

- Make Editorial a genuinely different app-launch surface: show real launcher-local recently opened apps in recency order, with an accurate localized label; keep existing quick-access shortcuts when no recent activity exists.
- Preserve Orbit's saved favorite order, hidden-app filtering, original icon art and touch targets; add sorting/empty/hidden checks and real Compose tap tests without permissions or migration.

- Calculate safe-area and font-scale responsive layouts on Minimal and Editorial: scaled clock and weekday, compact top spacing, four real Editorial shortcuts instead of eight in compact layouts, and omission of only the duplicated Minimal quick-access strip on very short screens.
- Preserve existing default-size layout and all original application icon geometry and gestures; add normal/compact/large-text unit checks and a 320×520dp Compose rendering test. Physical screenshot QA remains open.


- Add opt-in hold/drag/release selection from the expanded Orbit's existing Collapse control: only drop within a 20dp target after expansion can launch; cancellation and release outside any icon are inert.
- Keep ordinary Collapse tap, app-icon tap/hold, source icon artwork and all current controls. Provide drag target text feedback and geometry/Compose regression checks; physical gesture QA still open.


- Launch the single, current filtered app when keyboard Search is pressed; leave zero, multiple, empty, disabled and pending search results non-launching, for both Top and Bottom layouts.
- Add positive and negative Compose/Robolectric tests and the [implementation plan](PLAN_ONE_HANDED_2026-11-17.md).

- Correct first-load catalog failure: one retry button in All Apps, a truthful empty-state retry on HOME, and preserve the stale-catalog retry only when cached applications actually exist.
- Mark the current sort option as selected in the menu for accessibility; trim an obsolete Classic-HOME data notice from Settings without changing saved preferences.
- Add targeted UI regression tests for empty-error retry, cached-error display and selection semantics.

- Prevent stale app results during the 180ms search debounce, while preserving immediate clear and the background projection.
- Group Settings radio choices for screen readers; announce compact-grid app names once and preserve complete accessible labels.
- Remove the redundant technical subtitle beneath media controls on Minimal HOME; keep real media-key actions.

- Make 5/6-column All Apps labels compact and single-line with ellipsis rather than splitting words; preserve full accessible app names and two-line labels for 3/4 columns.
- Constrain the sort selector width so translated labels cannot crowd out the app count, and give Settings choices explicit radio-button semantics.

- Tighten All Apps header and grid spacing without altering 0.21 icon artwork, icon dimensions, hit targets, search, or sorting logic.
- Reduce Settings vertical noise: compact selectors and typography, flat native action rows with 48dp minimum targets, shortened RU/EN hints.
- Bring the collapsed Orbit label back next to its explicit central trigger; lift quick access on tall screens while preserving compact-screen spacing; remove duplicated swipe instruction but retain the accessible page switch, All Apps, HOME role action, and gesture behavior.
- Lift Editorial shortcuts slightly without changing its rock asset, artwork, or navigation.
- No changes to package identity, signing, persisted settings, permissions, Android launcher role, or app-owned icons. Physical Lenovo acceptance remains pending.


## 0.24.0-beta — Orbit organization and safer history management (candidate)

- Split the Orbit app manager into **Pinned** (saved order) and **Available** sections with explicit counts. Existing **Pinned only / All applications** filtering and search remain intact.
- Replace unexplained miniature arrow controls with 48dp accessible move-up/down actions, localized per-app spoken labels and clearly disabled boundary actions. Pinned item order still writes through the existing `moveOrbitFavorite` path; no storage migration.
- Add a proper search-clear action and IME Search handling in Orbit customization; clearing the query restores both groups without changing saved favorites.
- Add a confirmation before deleting launcher-local launch history: cancel leaves data untouched, confirm calls the existing clear callback exactly once. The dialog clearly distinguishes launch history from saved shortcuts and settings.
- RU/EN localization and Robolectric tests for reordering, visible grouping, search recovery, cancel and confirm.
- **Strict icon policy preserved:** no changes to `AppIconCache`, app icons, All Apps icon tiles, Orbit artwork or color modes. No new permission, network, app identity, preference migration or signing key.
- Exact-commit CI and Android emulator screenshots required before the signed release; physical Lenovo Legion Y70 acceptance remains outstanding.


## 0.23.0-beta — Quick Orbit management (candidate)
- App context sheet (opened by long-press in All Apps, Orbit, or quick access) now offers **Pin to Orbit / Remove from Orbit** without visiting Settings. Updates use the existing `toggleOrbitFavorite` and `onOrbitFavoritesChange` callback, preserving saved favorites and order.
- The 15-favorite limit is explicit: additional pins are disabled and show an explanatory label rather than silently doing nothing. Removing a favorite remains available at full capacity.
- Orbit customizer adds a **Pinned only / All applications** filter, preserving existing favorites order and search, with an empty-state explanation when no apps are pinned.
- RU/EN strings and UI regression tests cover pin/unpin, pinned-only filtering, the full-limit state, and persistent state updates.
- **Locked app icon contract unchanged:** original Android app artwork, 0.21 icon sizes/positioning, Original/Mono/INK preferences, no extra icon framing or artwork edits.
- No new permissions, services, network, analytics, database migrations, signing or application identity changes. Android CI and physical Lenovo Y70 checks remain separate acceptance gates.


## 0.22.0-beta — Restore app icon presentation from 0.21 (follow-up)
- Restore original `9d58c01c` (`0.21.0-beta`) application icon tiles: original 44dp artwork in a 51dp transparent host with no extra matte background or outline.
- Restore compact 304dp Orbit icon host and the original 0.21 icon spacing. Preserve the existing 48dp app hit targets, original 38dp artwork and centered ring/dot indicator.
- Keep the new 0.22 large clock, date, quick-launch dock, left-aligned All Apps masthead, navigation and settings; do not roll back unrelated features.
- No new permission, preferences migration, app identity, signing, search/sort, or HOME behavior change.


## 0.22.0-beta — Orbit icon simplification (follow-up)
- Remove the additional decorative concentric rings and cardinal tick marks introduced around the collapsed Orbit icon in 0.22. Keep only the original small ring and center dot, the 48dp touch target, the enlarged application layout, and the functional quick-launch dock.
- No change to Orbit opening, closing, app hit targets, animations, app data, theme settings, signing, permissions or Android HOME behavior.

## 0.22.0-beta — Distinctive MONOLITH home and app library
- Replace the duplicated small rotated time readout on the Minimal HOME with a clear 78sp live timepiece, localized long date and subtle MONOLITH wordmark. Preserve the slim interaction rail and AMOLED black background.
- Add a restrained precision dial to the collapsed Orbit, an explicit "OPEN ORBIT" label, and a quick-launch row showing up to four actual apps. The new shortcuts use the existing launch/long-press actions; the 48dp center hit target and wallpaper-safe empty-space dismissal remain unchanged.
- Increase the **visual** Orbit field and icon spacing while retaining the tested 8/12/15 geometry, 48dp independent app touch targets, original app ordering and reduced-motion respect.
- Give All Apps a left-aligned typographic masthead, hairline divider, slightly elevated sorting control, and adaptive matte icon trays. The tray scales for the existing user-selectable 3–6 column modes.
- Reduce persistent explanatory copy in Settings and enlarge its primary title. Existing settings data, navigation contracts, search behavior and icons remain intact.
- Add a Robolectric regression verifying the timepiece, dock, explicit Orbit cue, and unchanged center-hit-target bounds.
- No app ID or signing key change; no network, background data collection, permissions, or preference migration. **Device screenshot inspection and install-over remain release gates, not assumptions.**


## 0.21.0-beta — Precision visual refinement (candidate)
- Refine the existing AMOLED Reference HOME instead of introducing a new theme: brighter secondary typography and hints, a more legible vertical clock, a clearer central Orbit trigger and better-weighted 38dp Orbit app artwork inside unchanged 48dp hit targets.
- Improve Editorial shortcut icon legibility while retaining the offline rock artwork and original scene structure.
- Rework Settings into four intentional sections (Appearance, Orbit, App drawer and Management) with a consistent control style and an explicit Back action respecting the current navigation origin.
- Improve the All Apps header, four-column grid rhythm, app labels and search field silhouette; keep saved column count, sort logic and search position unchanged.
- Localize concise RU/EN descriptions; keep the accurate INK/Original fallback, search defaults, launch-statistics limitations and preservation of saved data.
- Add a Robolectric Compose regression for Settings sections and Back to All Apps. No permission, network, app ID, signing key, HOME gesture, persistence schema or media behavior changes.
- **Verification pending:** exact-head CI, preview APK, physical Lenovo Legion Y70 screenshot/motion/contrast acceptance. Static inspection of the user's 2026-11-12 video is not a device performance test. No stable 1.0 claim.


## Unreleased — Orbit action label clarification
- The expanded Orbit close action now reads “Collapse orbit” / “Свернуть круг” instead of “Close apps” / “Закрыть приложения”, which could wrongly suggest stopping running apps. This is a text-only UI clarification; the click handler, navigation, application lifecycle, accessibility dismiss description, settings, signing identity and permissions are unchanged.
- Verified against the actual `ReferenceHome.kt` onToggleOrbit handler. This entry is **not included in published signed `v0.20.0-beta.428`**; no new APK has been published for this change.

## 0.20.0-beta — Responsive catalog and Orbit interaction
- Moves drawer filtering and locale-aware sorting off the Compose UI thread to a cancellable background projection.
- Rejects older completed projections after a search, sort, hidden-app or app-catalog change; prevents transient display of newly hidden apps.
- Distinguishes pending data from a completed empty result without fabricating a zero-app count. Adds a visible 48dp Clear search action on the empty-results screen.
- Enables tapping free background space to dismiss expanded Orbit without obstructing real app shortcuts, media controls or swipe navigation. Closed HOME retains its explicit 48dp opening target.
- Adds JVM request-generation/privacy tests and Robolectric Compose UI tests, RU/EN labels and specific [device acceptance checks](PLAN_0.20.md).
- No new permissions, themes, tracking, preference migration or identity/signing change. No FPS or installed-device validation claim.
- [PR #43](https://github.com/lolokeksu09/MONOLITH/pull/43) merged to `main` at `4cd84776b511e7bdf7f3b0838ebb90e7553f128a` on 2026-11-11. [Android CI #427](https://github.com/lolokeksu09/MONOLITH/actions/runs/43081707883) passed, and [signed-release CI #428](https://github.com/lolokeksu09/MONOLITH/actions/runs/43082198569) verified pinned production signing and published [v0.20.0-beta.428](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.20.0-beta.428).
- Production APK: `MONOLITH-0.20.0-beta.428-signed.apk` with SHA-256 `49651d54ed9b7834b3a5b42300ffd6ebee7acf24d9751271aa87562e81186be6`. App package `dev.monolith.launcher`; real-device upgrade and behavior acceptance remain pending.


## 0.19.0-beta — Interaction-first patch
- Limits the central Orbit opening control to a real 48dp touch target instead of a 304dp invisible interactive region; keeps the central shortcut tappable when one app is visible.
- Closes Orbit before presenting a real application's long-press action sheet, while letting that sheet handle Android Back.
- Adds opt-in bottom drawer search for one-handed use; old installs retain Top without migration. Position is saved in the existing settings store.
- Adds IME-aware drawer layout and keyboard Search action. Retains debounce, immediate clear, app sorting and hidden-app behavior.
- Restores predictable Back navigation from Orbit/Hidden app settings to Settings, and from Settings back to its HOME or All Apps entry point.
- Adds a working All Apps action when the Editorial shortcut list is empty.
- Removes duplicated icon accessibility text from app grid artwork, keeping the real app-name label.
- Adds targeted preference, route, and Compose UI regression checks.
- Based on [product direction](PRODUCT_DIRECTION.md) and [implementation contract](PLAN_0.19.md). No performance/FPS, physical-device or stable-readiness claim.
- [PR #41](https://github.com/lolokeksu09/MONOLITH/pull/41) merged into `main` as `cf4086c3f0b4a36c0e12af28880262a094ee8ec4` on 2026-11-11. [Android CI #414](https://github.com/lolokeksu09/MONOLITH/actions/runs/43075481033) completed successfully and the pinned permanent signing certificate was verified.
- Published signed prerelease [v0.19.0-beta.414](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.19.0-beta.414) with production package `dev.monolith.launcher`. APK `MONOLITH-0.19.0-beta.414-signed.apk`, SHA-256 `e729700df3b59ebb04035f7019442626445867ea7a8cc460d596e0bac8cc97f7`. Physical install-over and device experience remain unverified.


## 0.18.0-beta — Reference polish
- Removes decorative MONOLITH / 01, 02, 03 counters from Minimal HOME, Editorial and All Apps while retaining navigation and Settings.
- Refines upper-left media spacing, unobtrusive Settings chrome and high-contrast grayscale cliff composition; keeps unavailable player metadata honest.
- Uses true AMOLED black on launcher-owned screens, with cleaner Editorial typography and a drawn divider instead of decorative dash text.
- Balances partially populated Orbit clusters (1–15 app counts) around their actual interaction center without changing saved favorites or complete 8/12/15 patterns.
- Includes 0.17 search debounce, immediate clear, localized page-indicator semantics and Compose UI tests.
- Debug preview is a separate app `dev.monolith.launcher.preview` labeled MONOLITH Preview; it does not overwrite or update the permanently signed `dev.monolith.launcher` or share its local preferences.
- Physical Lenovo Legion Y70 / Motorola Android 16 motion, gestures, accessibility and exact visual acceptance remain open. GitHub CI is not phone QA.
- Merged [PR #39](https://github.com/lolokeksu09/MONOLITH/pull/39) into `main` as `cdbda9baa68946ffbba22e300e3997c8ca887866` on 2026-11-11. [Android CI #400](https://github.com/lolokeksu09/MONOLITH/actions/runs/43060986709) succeeded and the pinned permanent certificate was verified.
- Published signed prerelease [v0.18.0-beta.400](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.18.0-beta.400) with production package `dev.monolith.launcher` and APK `MONOLITH-0.18.0-beta.400-signed.apk` (SHA-256 `b4ffeb5cc60790010a2e1cbc9cb62309aeb9223ad446f541346c610556b04a24`). Device install-over and visual QA remain unverified.

## 0.16.0-beta
- Adds Original, Mono and INK application-icon appearances across orbit, editorial shortcuts and All Apps; INK uses native Android 13+ monochrome artwork when available and original artwork otherwise.
- Adds persisted 8 / 12 / 15 orbit densities without truncating saved favorites, changing their order or bypassing hidden-app exclusions.
- Decodes density-aware icons off the main thread and separates cache entries by app, appearance and size within the existing 8 MiB bound.
- Uses a consistent rounded vector family for launcher-owned Back, Settings, search, clear, sorting, close and media controls while retaining accessible labels and 48dp targets.
- Simplifies editorial copy to one localized oversized day abbreviation and aligns All Apps with a compact editorial header, labeled search and two-line application names.
- Replaces active-player wording with honest system-media-key status; adds no notification or media permission and preserves the existing HOME role flow.
- Adds JVM coverage for preference defaults, density normalization, favorite preservation and all three orbit geometries.
- Merged into `main` via PR #35 on 2026-11-07 after successful exact-head PR CI. Physical-device acceptance remains open; signed release publication and install-over-0.15 verification are not established here.

## 0.15.0-beta
- Unified orbit expansion and collapse under one no-bounce spring, removing the index stagger and the abrupt animation-spec switch.
- Synchronized the center trigger with orbit progress and added soft close-label fades; the closed trigger is slightly easier to see.
- Reduced scene travel and matched incoming/outgoing fades for calmer page changes.
- Preloads the selected orbit icons off the main thread before the first expansion to avoid first-open placeholder pop-in.
- Keeps app touch targets disabled until expansion separates them, with boundary regression tests and unchanged 48dp targets.
- Crossfades the page indicator and raises action-hint contrast to 4.63:1 on black without brightening decorative rails.
- Adds localized orbit expanded/collapsed state and explicit open/action labels for TalkBack in Russian and English.
- Aligns clock refreshes to minute boundaries instead of recomposing HOME every 15 seconds; remembers orbit geometry by app count.
- Preserves application ID, signing configuration, HOME behavior, local settings, favorites, hidden apps and launch statistics. Physical-device motion acceptance remains required.

## 0.14.0-beta
- Fixed clipped vertical time/date and hold-hint rails with measured rotated bounds that stay inside the safe area.
- Removed the fixed-width media label and allowed the player hint to wrap instead of cutting off text.
- Reworked orbit expansion with a no-bounce spring, softer stagger and scale, a shorter controlled collapse, and symmetrical scene fades.
- Reduced visual weight around orbit icons, editorial shortcuts and navigation labels while preserving 48dp hit targets.
- Slightly opened the editorial gradients so the bundled rock texture remains readable.
- Preserved application ID, permanent signing configuration, HOME role, local settings, favorites and hidden-app data; physical-device visual and gesture acceptance remains required.

## 0.13.0-beta
- Replaced the 0.12 placeholder editorial mountain with a bundled, original grayscale cliff texture (offline, no borrowed TikTok artwork or wallpaper).
- Redesigned the Reference UI around the clip: true AMOLED black, refined vertical time/date typography, clean media transport icons, monochrome editorial quick launches and a more deliberate 15-app honeycomb orbit.
- Added a spatial expansion/collapse motion with stagger, page transitions and system disabled-animation support.
- Added a persistent orbit favorites picker (max 15, explicit order), hidden-app protection, and regression tests for spacing, ordering, bounds and collapsed hit targets.
- Moved app-drawer search to the top and refined the drawer grid and type sizing. Existing app ID, signing, Android HOME role and previous user preferences are preserved.
- Automated tests and signing are CI-gated; physical Lenovo Legion Y70 / Motorola Android 16 acceptance remains required.

## 0.12.0-beta
- Reference HOME is the only desktop; removed Classic HOME, Dock, pinned/folder UI, AppWidgetHost integration and obsolete backup/import controls.
- Removed obsolete home/widget persistence implementations and obsolete tests; old local data is not cleared during an upgrade.
- Retained Android HOME selection, app catalog, drawer, search, sorting, hidden applications, launch stats and media controls.
- Reference shortcuts now favor successful launches from MONOLITH, with alphabetical fallback.
- Simplified drawer settings and refreshed Russian/English resources and Android 16 device acceptance criteria.
- Kept application ID and permanent signing certificate unchanged; still beta pending device QA.

## 0.11.0-beta
- Added native Reference HOME mode inspired by the supplied TikTok clip: AMOLED minimal landing, touch/hold orbital app cluster, swipe to editorial weekday/artwork page and functional app shortcuts.
- Preserved full All Apps, settings, HOME role, widgets and classic layout through an explicit Reference HOME switch.
- Added active media transport controls (play/pause, next) without requiring notification access; player metadata is not accessible without an opt-in notification listener.
- Deterministic orbit ordering: Dock, pinned apps, then visible installed apps; hidden unpinned apps stay hidden.
- Added durable settings/JSON backup compatibility and JVM regression tests, preserving existing backup format version.
- Still beta pending Motorola Android 16 on-device review for gestures, playback dispatch and touch interactions.

## 0.10.0-beta
- Launching an app from the drawer, folder, home tile or Dock now returns MONOLITH to HOME, clearing stale drawer search and edit state
- Widget cards can be moved up or down; the ordered AppWidgetHost ID list is persisted without reallocating widgets
- Removing a widget now requires confirmation, preventing accidental loss of configured widgets
- Added regression tests for widget reordering, unchanged IDs, boundaries and persistent order
- Existing home layout, hidden apps, settings, backup format, per-widget height and permanent signing certificate stay unchanged
- Physical Android 16 HOME, gestures, widgets and OEM recovery remain a separate acceptance gate

## 0.9.0-beta
- Widget resizing controls: 128–512 dp heights in 64 dp increments, persisted per widget and restored after launcher restart
- Android AppWidgetHostView receives updated size options so responsive providers can render layouts appropriately
- Removed widgets also delete stored dimensions; widget IDs and sizes are never exported across installations
- Fixed invisible app filtering when the bottom search bar is disabled
- App drawer offers pull-down close gesture from its header, clear-search affordance and returns grid to the top after sorting/filtering
- Added focused JVM tests for resize bounds, height stepping and hidden search invariants
- Retained the existing Android HOME role, pinned apps, Dock, sorting, wallpaper and permanent signing certificate
- Still Beta until Lenovo Legion Y70 / Motorola Android 16 touch, wallpaper, IME and widget acceptance tests are performed

## 0.8.0-beta
- Redesigned All Apps as a full-height, wallpaper-backed drawer with a 4-column default and a compact header
- Search box moved to a bottom pill; Settings controls whether that search bar is displayed
- Added 25–100% drawer background opacity setting, separate from the HOME wallpaper preference
- Added an accessible swipe-up handle just above the Dock; the clock gesture and app button remain usable
- Android HOME intents reliably return to the desktop rather than leaving settings or drawer visible
- Saved drawer controls locally and in portable backups, with safe defaults for old backups
- Declared adjustResize to keep the bottom search usable with the keyboard
- Added backup and bounds regression tests; pinned signing certificate unchanged
- Beta pending physical device gestures, IME and wallpaper acceptance

## 0.7.0-beta
- Added a persistent 5-slot bottom Dock, independent from scrolling home content
- Long-press an application in All Apps and choose Add to Dock; long-press Dock icon to remove or move it
- Added opt-in Android system wallpaper rendering (static and live wallpaper), keeping AMOLED pure-black as the default
- Saved Dock order and wallpaper preference locally and in portable backups
- Existing backup versions 0.4–0.6 still import, with an empty Dock and wallpaper disabled by default
- Added dock capacity, order and backup rejection tests
- Existing signing certificate pinned to published 0.3.1–0.6 releases
- Beta release only; physical Lenovo/Motorola OEM acceptance remains mandatory before 1.0 stable

## 0.6.0-alpha
- Apps can be hidden from the drawer via long-press; the Hidden Apps screen in Settings restores installed apps
- Hidden app IDs persist after restarts and round-trip through home backups (older backup formats still import)
- App icons are decoded off the main thread and cached in a size-limited in-memory LRU
- Package changes invalidate cached icons to avoid stale app art
- Transient package-catalog errors preserve the last successfully loaded app list and show a retry rather than blanking shortcuts
- New unit tests for visibility, catalog refresh recovery and backup compatibility
- Permanent release signing remains certificate-pinned to the 0.3.1–0.5 signer

## 0.5.0-alpha
- All Apps menu: A–Z, Z–A, most frequently launched, recently opened, newest and oldest installation order
- Local-only launch counting for the frequent/recent modes (no Android Usage Access permission)
- Independent app drawer density (3–6 columns), labels, pin markers, and 40/48/56dp icon sizing
- Sort preference and drawer settings persist through app updates and home backup export/import
- Backwards-compatible import of existing 0.4 home backups
- New sorting and backup regression tests
- Signed GitHub Releases use the same pinned signing certificate

## 0.4.0-alpha
- Added validated home backup export/import through Android's system file picker.
- Portable backups preserve pinned app order, folder contents and grid preferences.
- Invalid/oversized backups are rejected without replacing existing desktop.
- Restored swipe-up navigation on the clock area without blocking widget touches.
- Added more focused JVM tests for backup round-trips and invalid files.
- Pinned stable release-signing certificate fingerprint in GitHub Actions; accidental key rotation fails CI.
- Retained Android package ID, HOME role flow, folders, app widgets, and existing local layout storage.

## 0.3.1-alpha
- Enabled permanent APK release signing with owner-controlled GitHub Actions secrets.

## 0.3.0-alpha
- Persisted home folders, rearrangeable icons and Android AppWidgetHost integration.

## 0.2.0-alpha
- Improved home layout, app actions, app grid settings and app list refresh.

## 0.1.0-alpha
- First native Compose HOME launcher.

## beta.624 — Reliability (audit #96, batch A)

Refresh open shortcut sheets on resumed lifecycle and package revision; mark privacy-preserving session boundaries without recording hidden action identities; keep Cyrillic й distinct from и while retaining ё/е and Latin accent tolerance; read all valid stored hidden IDs, including legacy lists beyond 2048. Physical checks remain open for beta.624.

## beta.624 — Performance (audit #96, batch B)

Separate drawer projection statistics from recent navigation; alphabetical and installation sorts retain the current result/scroll across launch-stat-only updates. Process-wide Android trim callbacks reduce retained icon budgets without raising a lower budget on Activity stop; foreground memory checks retain existing recovery policy. Cap per-package invalidation metadata at 512 unique packages per epoch, with a safe global invalidation on overflow. New regression tests; no measured CPU/RAM/frame improvement claimed.

## beta.624 — Adaptive Search 2.0 (audit #96, batch C)

Distinguish successful settled smart-search launches from ordinary launches and shortcuts in the existing opt-in bounded event store. Repeated search selections add a bounded score only within existing relevance tiers. No query text or hashes are stored. Disabled Intelligence, hidden apps and failed launches cannot teach search selections; legacy events remain readable. Search-specific scoring does not change Orbit or quick actions. Physical acceptance remains open for beta.624.
