# Phase 3C — targeted catalog refresh and bounded drawer warmup

Owner reported that signed v0.25.1-beta.561 works and explicitly instructed continuation with Motorola-inspired integration (2026-11-30 conversation). This authorizes Phase 3 development and beta delivery after CI, without representing independent or exhaustive hardware acceptance. All unobserved device checklist items remain open; the 1.0 stable gate and measured-performance requirements are unchanged.

- Coalesce package events in a fixed 150 ms window when visible; invalidate affected icons immediately, cancel pending work on stop, preserve the full onResume recovery.
- Query changed packages through PackageManager, replace only successful package slices (including removals), and fall back to a full scan on partial-query exception, unknown event, failed initial scan or overlapping refresh. Use the existing refresh cancellation and launch-history revision guard.
- Cache generations and Compose request revisions are scoped per package; full invalidation remains a separate generation. Preserve the 8 MiB bound, render coalescing and original Android artwork.
- HOME preloads only the first six current visible drawer results, after 350 ms, on IO while RESUMED, sequentially; cancellation on lifecycle/route/catalog change; no new cache, background service or permission.
- Focused tests cover burst batching, stop/destroy cancellation, partial package replacement/removal, fallback from overlapping refreshes, and unaffected icon generations. Existing CI must pass. Pre-fix execution, on-device performance measurements and hardware validation not performed. Independent implementation, not a proprietary Motorola code port.
