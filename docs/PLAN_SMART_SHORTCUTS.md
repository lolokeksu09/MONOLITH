# Smart Shortcuts — local recommendations

Owner approved the next functional patch; redesign deferred and no intermediate test runs.

- Extend the existing bounded Intelligence event with optional app-published shortcut ID, no labels, intent contents, text or new storage. Old JSON records without the field still load. Same opt-in, 128-event/30-day window, clear/disable lifecycle.
- Record only successful launcher-owned action dispatch, never a failed or hidden launch. Normal app launches have no shortcut ID. No automatic execution or additional permission.
- When Intelligence is enabled, query up to 32 actual enabled shortcuts using the existing current-user HOME host permission checks; otherwise keep the former four. Rank only current candidates for the selected activity by repeated uses, time slot and recency. Require at least two uses; keep platform ordering for ties and cold start. Show at most four, with existing text style and a localized recommendation hint. Never fabricate missing actions.
- Scope results to the selected visible installed app and HOME role. Restart load on opt-in changes; clear old results on changed keys. Existing action execution and failure handling remain authoritative.
- Tests: ranking, negative/cold-start cases, old/new persistence, successful-only collection and clear. Run existing mandatory final CI once. Physical dynamic shortcuts, permission loss and recommendation usefulness are unmeasured.
