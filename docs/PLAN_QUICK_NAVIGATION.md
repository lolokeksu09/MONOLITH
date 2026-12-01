# Quick navigation and prediction-aware warming

Single functional follow-up, visual redesign deferred. Quick navigation is optional and defaults off. The button uses the existing drawer header row and menu controls; original tiles and HOME layout are untouched.

- When the current unfiltered result is available, expose the latest visible app launched through MONOLITH and alphabetical letter targets (A–Z or Z–A only). Use current grid indices, Unicode initial code points, nonletters grouped under #, no re-sort. Close menu and cancel stale scroll target on request/result changes. No hidden or removed app, no app-history import. Reopen is an explicit user action.
- Reuse Intelligence scores in existing six-entry speculative drawer warmup, up to three predicted items plus normal first entries. Preserve memory pressure guard, lifecycle cancellation, style and render cache key. No app process launch.
- Use current clock when computing scores after a new successful event; only include personalized scores in nonblank smart-search requests so empty grid is not reset when a prediction changes.
- Add pure and Compose regression tests plus preference round-trip coverage. Single final CI, no intermediate runs. Physical UI, IME, navigation and latency validation remain open.
