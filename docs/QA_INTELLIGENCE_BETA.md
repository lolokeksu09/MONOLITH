# Combined Intelligence beta verification (2026-12-01)

Base `400b81913ccea604ffda08659aa1e39842371bf3` includes seven merged functional batches. Latest published production-signed baseline is beta.582; no new signed release or device pass is claimed here.

| Scope | Existing automated evidence |
| --- | --- |
| Interaction, persistence, search focus | #85 — 46627680576 |
| Search cache, memory budget and eviction | #86 — 46628848925 |
| Intelligence events, ranking, clear/disable | #87 — 46629843564 |
| Letter jumps, reopen last app, warming | #88 — 46631315479 (fixed test syntax) |
| Shortcut ranking and old/new event compatibility | #89 — 46633014231 |
| Catalog recovery and startup work policy | #91 — 46633950905 |
| Orbit reorder/animation, native icons and cache | #93 — 46635317556 |

Stabilization checks: final candidate CI is required; new regression tests cover current action-sheet target, recommended action visibility when Intelligence is on/off and combined settings/history recreation. These are source/test checks until the exact candidate CI completes.

## Release gate

- [ ] Exact candidate PR CI, review, merge, main CI.
- [ ] Dispatch existing android.yml on main; verify permanently signed job actually executed, certificate pin, release target and APK digest. No bypass of release trigger.
- [ ] Install over beta.582, retain favorites, hidden apps, all existing preferences, HOME role; keep stock launcher available.

## Physical checks — NOT RUN

- [ ] Default controls, opt-in swipe toggles, haptics and normal/fast/off motion, system reduced-motion precedence.
- [ ] Top/bottom search, focus/IME, wrong-layout query, fast edit/clear, letter jump, last-app reopen, hidden app exclusion and package replacement/removal while stopped.
- [ ] With Intelligence enabled, successful app and shortcut launches; repeated local time/session recommendations; clear/disable and relaunch without restored learned actions. Do not clear real history without owner consent.
- [ ] Open/close/interrupt Orbit, drag-select and cancel, reorder while visible, all icon modes and stale bitmap regression; retain native icon artwork.
- [ ] HOME recovery, enlarged text, TalkBack, media controls, background/foreground transitions.
- [ ] Capture comparable process memory and frame stats on beta.582 and new signed beta at identical display/animation settings. Record repeated start observations using collector; distinguish hot/warm/unknown and independently measure controlled cold start. Do not infer frame improvement from CI.
- [ ] Record exact firmware, installed version, signer, APK digest, screenshots and observations. No physical target currently observed; battery/thermal measurements remain separate.

Collector: `bash scripts/collect-device-acceptance.sh production /path/to/report.txt --launch` requires authorized ADB. It does not force-stop, install, clear data, grant permissions or change HOME role. Without --launch, it only reads device state. Start timings can be hot/warm and are not controlled cold-start measurements.
