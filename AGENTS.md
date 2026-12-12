# MONOLITH engineering rules

Start with [REPO_MAP.md](REPO_MAP.md) to locate the relevant implementation and tests.

- Production identity is `dev.monolith.launcher`; maintain the existing signing certificate and GitHub Actions Secrets. Never commit keys or replace the keystore.
- 0.12+ has one desktop: `ReferenceHome`. Do not reintroduce Classic HOME, the legacy Dock or old widget/backup UI unless the user explicitly requests it.
- Keep compatibility with the existing drawer settings, hidden app IDs and launch statistics. Do not erase legacy SharedPreferences, or silently migrate/delete user data.
- Preserve safe HOME role selection and a route back to the stock Android launcher. Do not replace lock screen, recents or SystemUI.
- Version is configured through `monolithVersionName` in `gradle.properties`; CI uses it for release metadata.
- Run `gradle --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` and verify disposable-key signing before merging UI changes. Main signed releases must match the pinned SHA-256 certificate.
- Provide Russian and English resources, accessible touch targets and grounded performance claims. Do not claim device validation based on CI alone.
- Focus new UI work on accurate, performant Reference-mode interactions and test them on Lenovo Legion Y70 / Motorola Android 16.

## Locked native application icons — user decision 2026-11-12

**Do not redesign, reinterpret or decorate app-owned icons in future MONOLITH releases.**
Their appearance comes from the installed app's Android activity icon, not from MONOLITH.

- `AppIconStyle.ORIGINAL` is the default and canonical experience. Render the original application's artwork with original shapes, colours, alpha and proportions. Do not substitute generated icon packs, Material icons, replacements, custom masks, saturation filters, blur, tints, strokes, shadows, badges or new rounded-square/circle backplates.
- **Approved presentation baseline (0.21):** `DrawerAppTile` has a transparent 51dp host with 44dp source artwork; `OrbitCluster` has 38dp source artwork and independent 48dp hit targets. Do not change these visuals as part of a generic premium redesign. Existing composable motion may move/fade a shortcut, not edit its bitmap.
- Existing `Original / Mono / INK` settings are an explicit user-choice feature. They must never be silently selected, reset or forced by a redesign or upgrade. Only `Original` promises fully original colours; `Mono` and `INK` are intentional opt-in exceptions, not design defaults. Preserve saved preference keys.
- Do not add icon containers or borders in All Apps or Orbit. Avoid extending the legacy Editorial shortcut frame. Layout and typography around icons may evolve; application artwork may not.
- Any future icon presentation change requires an **explicit, separate user request**, its own scoped PR, visual review and corresponding update of this rule. No implicit exception for a "premium" redesign.
- Keep the corresponding CI contract check `python3 scripts/check_native_icon_fidelity.py` passing. Do not weaken/delete it simply to satisfy an unrelated design change.

## CI efficiency baseline
Follow the [Ventry CI efficiency standard](https://github.com/lolokeksu09/ventry-engineering-architecture/blob/main/docs/QUALITY-GATES.md#cicd-efficiency-standard-mandatory-for-architecture-audits). MONOLITH already enables Gradle task-output caching; preserve it for compatible preview builds, allow isolated PR cache reuse, and run tests/lint and disposable signing without cached verdicts. Native icon fidelity, isolated Preview ID, pinned production signer and release conditions must remain intact. CI is not physical launcher acceptance. Compare measured cold/warm runs before claiming a benefit.

## Shared Ventry Engineering Protocol
Use the pinned [VEP delivery contract](https://github.com/lolokeksu09/ventry-engineering-architecture/blob/f940fd0e2b098bb48bbb12afe7f60a8395194f6d/docs/AGENT-WORKFLOW.md#ventry-engineering-protocol-vep) and [completion criteria](https://github.com/lolokeksu09/ventry-engineering-architecture/blob/f940fd0e2b098bb48bbb12afe7f60a8395194f6d/docs/QUALITY-GATES.md#vep-patch-completion-and-self-correction). Use the pinned goal-directed guidance: define outcomes and acceptance criteria, select one lifecycle/phase owner and focused specialists without duplicate routing, resume the approved roadmap package, and deliver complete coherent behavior within that phase. If an approach fails, try another within scope and complete independent work without weakening mandatory checks. Record actual skills, acceptance criteria, exact evidence, failures and root-cause corrections in the same feature PR; do not start a parallel workflow. Preserve native icon fidelity, Reference HOME, storage compatibility, preview identity, production signer, device acceptance and the owner-approved phase boundaries. Central references do not imply automatic skill activation, new permissions, release authorization or duplicate CI.

## Owner-approved development sequence (2026-11-30)

- Follow [the current roadmap](docs/ROADMAP.md): repository cleanup and behavior-preserving architecture refactor first; existing defects and device acceptance second; Motorola-inspired independent features third.
- Owner reported that signed v0.25.1-beta.561 works and explicitly instructed continuation with Motorola-inspired integration (2026-11-30 conversation). This authorizes Phase 3 development and beta delivery after CI, without representing independent or exhaustive hardware acceptance. All unobserved device checklist items remain open; the 1.0 stable gate and measured-performance requirements are unchanged.
- Keep Activity as Android platform adapter, durable launcher state in lifecycle-aware ViewModel/StateFlow, local gesture and animation state in Compose. Split large UI files by responsibility without changing native icon fidelity or layout during phase 1.
- Do not delete historical documents, branches or user data just because they are old. Consolidate current status and mark historical scope explicitly. Do not mix bug fixes or new features into an architecture-only patch unless required to preserve behavior.
