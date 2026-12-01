# Startup and resume optimization

Owner approved the next functional patch; design deferred and no intermediate test runs.

- Keep HOME rendering independent of the full drawer projection. Delay speculative non-visible projection 250 ms; opening drawer immediately cancels delay, existing identity guards reject stale results, completed current results survive route changes. Existing 350 ms icon warmup and six-icon/memory bounds remain.
- Move the Android memory-info IPC to IO, apply result on main only within the foreground job. Cancel on pause and low-memory; stopped budget cannot expand an already reduced budget. No changed bitmap rendering.
- Keep package observer alive and full catalog recovery after every STOP or new Activity. When the Activity only pauses while still STARTED, retain the current scan or ready catalog; retry errors and initial unscheduled load. Explicit retry/package-refresh paths unchanged. Do not trade package correctness for aggressive TTL caching.
- Lazy initialize shortcut service and launch stats storage, avoid no-op empty Intelligence writes. Alphabetical/install-date sorting skips unnecessary stats lookup and per-comparison default allocation; frequency and recency semantics unchanged.
- Add ViewModel regression tests for initial/continuous/stopped resume and failure recovery. Existing Compose, sorting and package observer tests remain mandatory. No startup or frame-time speedup claim without comparable physical measurements. Run one final CI; no intermediate test executions.
