# Search preparation and adaptive icon cache

One owner-requested functional performance patch, no redesign or intermediate test runs.

- Prepare normalized label/package, tokens, initials and transliteration once per immutable catalog for smart search. Reuse a single composition-owned prepared index on the worker dispatcher. Replace on catalog changes, hide IDs at query time; no persisted index or query log. Disabled and blank search keep the previous direct path. Preserve rank priorities, sort, cancellation boundary and request identity.
- Retained icon LRU is 8 MiB normally, 4 MiB on low-RAM devices or Activity stop, 2 MiB on reported low memory. Foreground resume reads Android memory status; no polling or permissions. Legacy low-memory callback is best effort on modern Android. Bounds apply to LRU allocations, not all rendered bitmaps or in-flight work. Resize without recycling displayed bitmaps or disturbing package invalidation. Skip speculative drawer warming below normal capacity.
- Tests: search cache reuse, catalog replacement, hidden filtering, sorted parity; memory policy and eviction. Run mandatory checks once on final PR. No device performance measurements or APK claim yet.
