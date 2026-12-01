# Frame work isolation

One functional performance patch; owner deferred redesign and requested no intermediate test runs.

- Source evidence: OrbitCluster reads all asynchronously loaded bitmap states via a positional list; a single bitmap completion can invalidate the cluster. Move the read to individual restart scopes keyed by app ID. Preserve eager warm requests, geometry, 48dp hit targets, 38dp artwork, placement/draw phase progress reads and threshold semantics.
- Source evidence: drag preview reads selection inside outer layout scope. Move that state read to an independent text composable; input handlers still read/write the same selection state and cancellation boundary.
- Icon producer must not carry a previous bitmap when identity/style/density/package revision changes. Initialize keyed state from an exact cache hit or null, load misses on IO, prevent old effect publication from reaching new keyed state. Preserve bitmap rendering and invalidation generation checks; no recycled bitmap.
- HOME clock only ticks in RESUMED lifecycle, refresh immediately on resume, normalize to displayed minute. Remember date/time formatter per locale; cache Editorial date text by day.
- Add regression for app reordering and unchanged Orbit input semantics; existing animation, icon and cache tests remain. No measured improvement claim until controlled frame/recomposition measurements on device. Final CI only.
