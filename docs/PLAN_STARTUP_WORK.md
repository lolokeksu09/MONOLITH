# Startup work scheduling

One functional performance patch, no visual redesign or intermediate test runs.

- Activity marks cold start and STOPPED gaps for a full recovery scan. Changes of HOME role also recover. Pause-only resumes reuse a ready catalog or existing active scan, retry failure and initial missing catalog. Preserve explicit retry, package-change batching, cancellation/revision and history pruning. Do not rely on broadcast delivery during stopped gaps.
- Delay speculative HOME drawer projection until a frame is available. If drawer opens first, restart immediate projection; settings do not need projection. A matching completed request is reused across screen changes. Preserve identity, hidden filtering, settled query and index ownership. Existing warmup bounds and foreground guards remain.
- Resolve LauncherApps service lazily at first shortcut query or execution; keep platform permission checks. No new dependencies, storage format, permission, signing or native icon change.
- Add resume/recovery and drawer policy tests; run existing full final CI. Compare cold/warm startup and frame timing on the target device before claiming a measured performance improvement.
