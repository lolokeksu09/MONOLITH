# MONOLITH physical-device acceptance

Target: Lenovo Legion Y70 with Motorola Android 16 firmware. For each check, record date, firmware, tested signed APK tag and pass/fail evidence. CI success is not device success.

**Latest published production-signed candidate (release metadata):** [v0.25.1-beta.582](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.25.1-beta.582) (2026-12-01; source `11a8e2e`). [Release CI](https://github.com/lolokeksu09/MONOLITH/actions/runs/46621932518) verified permanent signing and published the APK. GitHub reports SHA-256 `ecdb26e554cb0fd587c31ca7c1e5e9e6d31aef0857accbe73b891afce477a691`; artifact bytes have not been independently checked. **Exact installed build and physical acceptance remain unverified.**

**2026-11-12 screenshot-only checkpoint:** Four user-provided images show collapsed/expanded Orbit, All Apps and Settings. See [the screenshot QA evidence record](QA_0.20_SCREENSHOT_2026-11-12.md). This is a **partial visual rendering observation, not a hardware QA pass**: installed release identity, gestures, install-over, HOME recovery, TalkBack and actual responsiveness remain unverified. **All device-test checkboxes below remain open.**

## 2026-11-30 — v0.25.1-beta.561 owner feedback and detailed acceptance (open)

Owner reported that signed v0.25.1-beta.561 works and explicitly instructed continuation with Motorola-inspired integration (2026-11-30 conversation). This authorizes Phase 3 development and beta delivery after CI, without representing independent or exhaustive hardware acceptance. All unobserved device checklist items remain open; the 1.0 stable gate and measured-performance requirements are unchanged.

The report is qualitative; installed build identity, individual paths and measurements have not been independently observed.

- [ ] Verify installed production package version `0.25.1-beta.561`, versionCode `10561`, and same-signer install-over without uninstalling; verify favorites, hidden apps and settings survive.
- [ ] Verify HOME role, repeated HOME/Back navigation, stock launcher recovery, dismissal of confirmation dialogs and stale search reset.
- [ ] Rapidly type/clear/repeat a drawer query; check all sort modes, hidden apps and icon refresh after package updates while HOME is stopped.
- [ ] Open/close Orbit repeatedly with normal and reduced motion; test launch, cancel, drag, long press and no accidental tap during exit.
- [ ] Check Original/Mono/INK, Minimal and Editorial visual fidelity, TalkBack and larger fonts; compare frame timing under matching conditions before claiming speedup.

Use the existing read-only evidence collector `bash scripts/collect-device-acceptance.sh production /path/to/report.txt --launch` with an authorized ADB target. Manual interaction checks remain separate. No phone connection or physical observations were available for this record.

## 2026-11-17 screenshot follow-up — INK and HOME status (open device checks)

Four user-provided screenshots show Minimal, Editorial, All Apps and Settings, with **INK explicitly selected**, a nearly invisible-looking `Диск` entry and `Сделать главным экраном` at the bottom of HOME. The screenshot does **not** prove the installed version, underlying bitmap alpha, a render failure for every app, or that MONOLITH already holds the HOME role.

- [ ] On Lenovo, confirm installed `dev.monolith.launcher` version via Settings/App info or `adb shell dumpsys package dev.monolith.launcher` before comparing. Verify `v0.25.0-beta.487` if testing that release.
- [ ] Compare `Диск` and other faint icons under INK and ORIGINAL; take paired screenshots at the same display scale. On the new Preview, a fully transparent/near-invisible monochrome bitmap should fall back to the unchanged original app icon; verify no tint or layout regression for already-valid INK icons.
- [ ] Inspect HOME role **read-only** with `adb shell cmd role holders android.app.role.HOME`. If it does not contain `dev.monolith.launcher`, the displayed `Сделать главным экраном` prompt is expected; select MONOLITH through Android's normal default-home flow, then confirm the prompt disappears after returning to the app.
- [ ] If the role holder **is already** `dev.monolith.launcher` while the prompt remains, record `adb shell dumpsys package dev.monolith.launcher`, exact firmware, and a screenshot/video after returning to MONOLITH. Treat this as a suspected ROLE_HOME state bug, not as a confirmed one from the screenshot alone.
- [ ] The gray capsule over the Antigravity / Authenticator row may be unrelated system overlay; repeat the screenshot after disabling visible floating/overlay UI before attributing it to MONOLITH.

**No HOME-role mutation or production update is performed by this audit.**

## PR #54 Preview — P5 performance, history and HOME recovery (hardware gate open)

Run `bash scripts/collect-device-acceptance.sh preview /path/to/report.txt --launch` using an authorized connected `adb` device and the installed Preview. The script writes device/installed APK identity, current HOME role holder, warm `am start -W` timing and renderer frame stats. Omitting `--launch` leaves the foreground app unchanged. **The script does not select HOME, install, clear user data or force-stop any process.** Record the report path and the tested APK commit in the acceptance evidence.

- [ ] Record run date, actual firmware/fingerprint, screen resolution, scale, APK identity and HOME-role holder; verify that it is still the expected launcher.
- [ ] Collect at least three **warm** start observations and app frame timing with the same settings and compare with previously installed release. Do not claim a cold-start or a measured speedup from one CI pass.
- [ ] Launch an app during a pending background catalog refresh and then return. Check history increments only once and Editorial order reflects the latest launch.
- [ ] Clear MONOLITH launch history while a catalog refresh may be running. Verify the cleared state remains empty after the scan ends; pinned apps and stored preferences remain unchanged.
- [ ] Verify Android Back and stock HOME recovery on device. **Only after verifying existing permanent signing**, install over the prior signed production APK and check retained favorites, hidden apps, search/sort preferences and HOME role; do not uninstall to upgrade.
- [ ] Enable TalkBack and enlarged fonts; verify the All Apps search, Orbit gesture alternative, Editorial shortcuts, media actions and HOME page navigation.

**All device checks remain NOT RUN until actual Lenovo observations are recorded.**

## Orbit trigger contrast/semantics follow-up (device checks OPEN)

- [ ] Compare the collapsed trigger on the same phone/display brightness with the previous signed beta. The optical ring should be clearly visible, but the 48dp hit area should remain localized to the center.
- [ ] Test collapsed trigger tapping, long press, expanded Collapse tap, hold-and-drag app selection, release outside icons and Android swipe-up. Confirm no accidental app launch or lost swipe gestures.
- [ ] Enable TalkBack: the collapsed control should announce a button, its action and collapsed state; after expansion the Collapse control should announce a button and expanded state.
- [ ] Repeat with enlarged font and system reduced motion; no labels should overlap the Orbit icon targets.

**Checks remain NOT RUN until observed on Lenovo.** Compose tests are not physical touch or visual evidence.

## PR #54 Preview — P4 real Editorial recent shortcuts (not device-tested)

- [ ] Launch two different apps from MONOLITH, open Editorial and confirm only real locally recorded recent apps appear in most-recent-first order under the localized `RECENT IN MONOLITH` header.
- [ ] Tap and long-press recent shortcuts and confirm launch, return HOME and app actions are correct. Ensure Orbit saved favorites are still in their saved order.
- [ ] Hide or uninstall the most recent app. Check it is absent from Editorial and no stale shortcut remains. Clear launch history; Editorial should show usable real quick-access fallback, not fabricated recent apps.
- [ ] On compact and regular display settings, verify the 4/8-item limit, RU/EN label width, and untouched original artwork. All Apps navigation via footer and the empty state must remain functional.

**All four physical checks are still open.** Robolectric tests alone are not a Lenovo hardware pass.

## PR #54 Preview — P3 safe-area responsive composition (not device-tested)

- [ ] Compare Minimal at normal and maximum supported system text scaling. The clock, media buttons, Orbit center and available shortcuts must not overlap; the clock must remain readable.
- [ ] Test effective safeDrawing bounds equivalent to 320 × 520dp and 320 × 640dp, plus normal 412 × 860dp. Record device, font scale and screenshots. The very short layout should omit only the duplicated Minimal quick-access panel, while preserving Orbit and All Apps.
- [ ] Open Editorial at these sizes. Check the scaled weekday, date, real shortcuts (up to four when compact), background artwork and bottom navigation; verify no interaction is hidden under Android bars.
- [ ] Test long press actions and media keys with larger fonts, and return from HOME. Verify application original icons unchanged.

All four checks above are **NOT RUN on Lenovo**; Compose tests are not pixel-level screen evidence.

## PR #54 Preview — Orbit hold/drag/release and search IME quick launch (not device-tested)

**Exact source:** `e0cb52dd59b5ecf82d0fae3b32a05eddf4e7c2d1`, [Android CI #44025481548](https://github.com/lolokeksu09/MONOLITH/actions/runs/44025481548) succeeded (unit tests, Lint, debug build, icon guard and disposable-key signature check). This is a **separately installed `dev.monolith.launcher.preview`** debug build, not a production-signed update to the installed launcher.

- [ ] Record the installed Preview package/version, device firmware, resolution, display scaling and font size; check that the production HOME launcher and recovery path remain intact.
- [ ] Open Orbit with the usual center tap, then tap **Collapse orbit** without dragging: it must close normally. Repeat with TalkBack.
- [ ] Open Orbit with 1, 8, 12 and 15 actual installed shortcuts. From **Collapse orbit**, long-press, drag to a shortcut and release; verify exactly the intended application launches once. Verify name preview, animation readiness and no accidental parent swipe or page change.
- [ ] Release a drag between icons or away from the cluster; cancel mid-gesture and return from Android Back. None of these should open an app. Confirm direct icon tap and icon long-press context actions still work.
- [ ] Verify the drag gesture with reduced animations, larger font, system gesture navigation, landscape if supported and smaller effective display bounds. Ensure the caption does not overlap actionable footer controls.
- [ ] Search for a single app using both Top and Bottom IME search and press keyboard Search; verify launch and return to HOME. Repeat with zero, two and rapidly changing results; these must never auto-launch.
- [ ] Confirm Favorites order, hidden apps, Original/Mono/INK preference and other stored settings remain unchanged. Recheck normal swipe-up drawer and Minimal/Editorial page navigation.

**All boxes remain open until directly observed on the actual phone.** Passing Robolectric touch injection is not proof of real Android touch arbitration or OEM gesture behavior.

## 0.20 signed beta — catalog responsiveness and Orbit dismissal (not device-tested)

**Exact signed candidate:** [v0.20.0-beta.428](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.20.0-beta.428), built from merged [PR #43](https://github.com/lolokeksu09/MONOLITH/pull/43); requirements in [PLAN_0.20.md](PLAN_0.20.md). All hardware checks below remain open, regardless of CI success.

- [ ] Search a large installed-app list in both RU and EN with Top and Bottom search. Confirm keyboard input stays responsive and the filtered result matches the settled query. Record actual observed latency if available; do not infer FPS from architecture.
- [ ] Rapidly edit queries and switch A–Z / Z–A / frequent / recent / installation sorting; confirm no stale old results appear and no false `No applications found` state appears while still calculating.
- [ ] Hide an app from its action sheet and immediately inspect the drawer: that hidden ID must not reappear while a previous background result completes. Repeat after refresh/reboot; test unhide.
- [ ] Search for an impossible app, use the visible Clear search action, verify the full list returns and focus/IME behave in Top and Bottom layouts. Verify clear icon remains usable.
- [ ] Expand Orbit, tap an empty scene area to dismiss, and separately verify that icon taps, icon long-press, system media controls, swipe navigation and explicit Close work. A tap outside the **closed** 48dp center trigger must not open Orbit.
- [ ] Repeat expanded Orbit with a single centrally placed icon, then with 8 / 12 / 15 icons, to ensure the background action does not block shortcuts.
- [ ] Test TalkBack reading order for background dismiss and empty-search clear, enlarged fonts, reduced motion, safe drawing insets and IME visibility.
- [ ] Before marking installed-update acceptance, install a **permanently signed** candidate over the previously signed `dev.monolith.launcher` without uninstalling. Verify the pinned certificate, saved settings, favorites and stock-HOME recovery.

## 0.19 signed beta — not device-tested

Apply these checks to the exact signed [v0.19.0-beta.414](https://github.com/lolokeksu09/MONOLITH/releases/tag/v0.19.0-beta.414) build merged through [PR #41](https://github.com/lolokeksu09/MONOLITH/pull/41). Do not mark complete based on CI or successful signing alone.

- [ ] Tap the center of the closed Minimal screen; the 48dp trigger expands Orbit. Tap the surrounding former 304dp invisible region; it must **not** unexpectedly toggle Orbit.
- [ ] With exactly one available Orbit shortcut, expand and tap its central icon; verify the actual application opens rather than collapsing the Orbit.
- [ ] Long-press an Orbit icon, inspect the app actions sheet, press Back to dismiss it and verify navigation is stable. Check opening/closing interruptions, rapid taps, TalkBack and reduced motion.
- [ ] In Settings choose Top then Bottom search. Confirm Bottom is reachable with one hand while preserving focus/clear, search result filtering, sorting and hidden-app exclusion. Reboot and verify saved placement. Previous installations must remain Top without user action.
- [ ] Open Bottom search with the IME, type and clear, press the keyboard Search action, inspect system insets and keyboard overlap. Repeat in Russian and English at default and large font size. Test Top and search-disabled paths.
- [ ] Use Android Back through HOME → Settings → Orbit apps (or Hidden apps) → Settings → HOME; then All Apps → Settings → All Apps. Confirm no accidental exit or lost input.
- [ ] With no visible shortcuts on Editorial, use the explicit All Apps action and confirm the drawer opens. With shortcuts, test real launch and long-press.
- [ ] Check the All Apps icon tile with TalkBack and confirm the app name is not announced twice from the icon and text.
- [ ] Compare Minimal / Orbit / Editorial / All Apps screenshots and actual motion to the supplied video on Lenovo Legion Y70 / Motorola Android 16. Record real performance rather than assuming a speedup.
- [ ] Install the *permanently signed* `MONOLITH-0.19.0-beta.414-signed.apk` over an earlier same-certificate `dev.monolith.launcher` release (versionCode `10414`) without uninstalling. Confirm certificate continuity, HOME role recovery, sorting/search preferences, favorites, hidden apps and launch history. Debug Preview cannot update the production app.

## 0.18 signed release / optional debug Preview checks

- [ ] **Production update:** install the permanently signed `MONOLITH-0.18.0-beta.400-signed.apk` over an existing same-certificate MONOLITH installation (no uninstall); verify `dev.monolith.launcher`, versionCode `10400`, preserved settings, favorites, hidden-app list and launch history. Confirm HOME is still recoverable.
- [ ] **Optional debug Preview:** install `MONOLITH Preview` beside production with package `dev.monolith.launcher.preview`; verify separate app data and that the original launcher is intact. Preview is **not** the release APK.
- [ ] Check the Minimal screen against the provided video: quiet media controls upper left, vertical clock at left, uncluttered empty center, subtle Settings access.
- [ ] Expand Orbit with 1, 3, 5, 7, 9, 10, 11, 13, 14 and 15 installed apps. Check centering, symmetry, 48dp tap targets, no premature taps, and appearance modes.
- [ ] Check the Editorial screen against the video: one oversized localized weekday, right-side original rock art, compact quick apps and greeting. Test RU/EN and large fonts.
- [ ] Verify gesture transitions, reduction of motion, HOME role selection/recovery, app launches, local settings and device insets.
- [ ] Verify 0.17 drawer search, clear, sorting, screen-reader state and app-catalog error behavior.

## 0.16 / INK additions

- [ ] Select Original, Mono and INK in Settings; verify orbit, editorial quick access and All Apps use the same mode after process restart and reboot.
- [ ] On Android 13+, compare apps with and without native monochrome adaptive-icon layers. INK must show supplied monochrome artwork and visibly retain Original for unsupported apps; no blank icons or generic brand replacements.
- [ ] Confirm an upgrade with no new preference keys starts at Original / 15 and retains existing drawer, hidden-app, launch-statistics and favorite data.
- [ ] Select 8, 12 and 15 visible orbit apps. Restart and confirm the choice; switch 15 → 8 → 15 and verify all original favorites and their order return without deletion.
- [ ] At each density, verify icon spacing, launch/actions, cold first opening, interrupted/reversed motion and no accidental tap while targets overlap.
- [ ] Review editorial in Russian and English at default and 1.3x fonts: one oversized localized day abbreviation, no repeated `THURSDAY` / `Today`, readable date/time/greeting and offline rock.
- [ ] Review All Apps in Russian and English with IME open/closed, clear/disabled search, every sort, hide/unhide, empty/error catalog and large fonts. Compare provisional top search with one-handed reach before finalizing its position.
- [ ] Inspect Back, Settings, search, clear, sorting, close and media controls for consistent artwork, accessible names, press/focus/disabled states and 48dp targets.
- [ ] With no player and a compatible real player, verify honest `status unknown` copy and working play/pause/next dispatch. Confirm no track/artist fabrication and no new permission prompt.
- [ ] Repeat TalkBack and reduced-motion checks for every new mode/density and all added controls.

## 0.15 regression checklist

- [ ] Install the new APK over an existing permanently signed MONOLITH release; verify the same app ID, certificate, no uninstall and no crash.
- [ ] Select MONOLITH as HOME; repeatedly navigate home from apps and restore the stock launcher through Android settings.
- [ ] Reboot and confirm HOME behavior, drawer sorting, search and hidden-app preferences persist.
- [ ] Tap/hold the center of the AMOLED page: orbit opens and collapses without a visual snap, only visible installed apps are shown, icon taps launch reliably. Check shared spring, synchronized trigger/close-label fades and 48dp hit targets under 1.3x font scaling. Interrupt opening with Back or HOME; taps during overlapping movement must not launch an app.
- [ ] Verify complete vertical time/date and hold hint remain visible inside the left safe area on both orbit states; confirm media hint wraps without clipping in Russian and English.
- [ ] In Settings choose/reorder 15 orbit favorites, relaunch/reboot, verify order and hidden-app exclusion. Confirm a 16th selection is blocked.
- [ ] Check reduced-motion system setting: app icons, page indicator and page transitions are not forced to animate. Confirm indicator crossfades when motion is enabled.
- [ ] With TalkBack, verify orbit expanded/collapsed state and Open application / Application actions in Russian and English. Confirm action hints remain readable on the physical AMOLED screen.
- [ ] Swipe left/right between minimal/editorial pages; grayscale rock appears offline and quick icons launch apps; Back and HOME behave correctly.
- [ ] Swipe up or tap All Apps; search with keyboard, clear/disable search, change sorting, hide/unhide an app.
- [ ] Verify landscape/rotation where supported, system bars, gesture-navigation insets and large system font sizes.
- [ ] Media play/pause and next track work with a compatible media player; no crash when no player is active.
- [ ] With a simulated package catalog error, previous app catalog remains visible and Retry works.
- [ ] Verify old Classic UI and its settings are unreachable; old user data must not be automatically cleared.
- [ ] Measure cold start, scroll responsiveness and orbit animation smoothness. Compare first opening after process start with later openings and check late icon pop-in or frame drops.

Never uninstall the stock HOME app; keep a working system fallback.

## Post-.582 combined candidate — device acceptance (NOT RUN)

Record exact installed version/code, firmware, signer continuity and APK digest. Candidate must be published before production install-over. Never uninstall or clear app data for an update. Use an isolated Preview if destructive fixture setup is necessary.

- [ ] Settings: original defaults and saved icon mode, favorites and hidden IDs survive update; toggle haptics, HOME and drawer gestures, autofocus, motion modes; verify accessibility and actual keyboard visibility.
- [ ] Search: English/Russian, transliteration, keyboard layout, initials, literal unique IME, repeated typing/clearing, hidden exclusions, all sort modes.
- [ ] Intelligence: initially off; repeated real launcher-local launches; test time context, sequence predictions, pinned priority, hidden apps and no automatic launches; disable/clear only after consent for losing learned history.
- [ ] Smart Shortcuts: real published shortcuts on default HOME, repeat a shortcut, observe recommendation; revoke HOME role via normal Android settings and check absence; hide/remove a synthetic app with its action sheet open. No fictitious app-published actions.
- [ ] Quick navigation: letters in A-Z/Z-A, no alphabet jumps for nonalphabetic sorting, reopen latest visible app, preserve query/scroll transitions.
- [ ] Performance: same device, screen scale, icon style, power/thermal conditions and app population; record at least three warm observations per build, plus separately controlled cold starts only on isolated test target. Measure frame timing while scrolling and opening/collapsing Orbit; record PSS and energy observation under matched use. Existing read-only collector does not measure cold launch or energy. No forced stops of production launcher in this checklist.
- [ ] Package change and recovery: install/update/remove a test app while HOME active and stopped, verify catalog and icon freshness; interruption, exit-motion gestures, rotation, TalkBack and stock HOME fallback.

Source/CI evidence: all seven PRs passed; #93 Lint inventory contains 12 warnings (DataExtractionRules 1, GradleDependency 6, NewerVersionAvailable 2, OldTargetApi 1, PluralsCandidate 1, UseKtx 1). These do not certify physical behavior. No authorized emulator/device execution observed in this session. Keep all physical items open.
