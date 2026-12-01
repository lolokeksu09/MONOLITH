# Startup optimization — bounded scheduling and foreground reuse

One functional performance patch; no intermediate test runs, no redesign, no data/schema/signature changes.

- Initial creation, stopped lifecycle recovery, HOME role change and explicit retries always perform the full scan. An uninterrupted foreground pause/resume may reuse a successful full catalog younger than 30 seconds or an already active scan. Failed/stale catalogs refresh normally. Use monotonic time; package observer and scoped refresh continue unchanged. No periodic polling.
- Defer nonessential drawer projection by 250 ms on non-drawer screens. Opening All Apps immediately cancels the delay and computes the exact request. Keep prior request identity rejection; reuse an exact already-published result. Existing HOME ranking and hidden-app safety unchanged. No prelaunch of apps.
- Lazily resolve Android shortcut service when actions are requested; keep existing HOME permission and query restrictions.
- Unit policy and ViewModel integration tests; final CI includes existing Compose tests, lint, build and signing checks. Use existing device evidence script for measured warm runs and separate cold-start/real interaction acceptance. No measured improvement asserted.
