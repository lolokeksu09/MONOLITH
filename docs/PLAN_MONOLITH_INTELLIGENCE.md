# MONOLITH Intelligence — bounded local prediction

Owner request: functional additions in one large patch; design deferred and no intermediate test runs.

- Independent opt-in, default off. Store at most 128 successful launcher-local app/shortcut launch events in a separate SharedPreferences file; timestamp and six-hour local time slot only. No raw search queries, background monitoring, Usage Access, network or backup. No import of older global stats. Prune future/expired events at read/resume/record; 30-day scoring window.
- Turning off deletes learned events; existing aggregate launch counters remain intact. Existing Clear Launch History clears both. No collection for failed or hidden launches. Hidden apps cannot be recommended while hidden.
- Time context: at least two observations in the current local six-hour bucket. Next-app heuristic: at least two adjacent transitions from the last app within 20-minute sessions; reject unrelated long gaps; cap scores. No ML/neural-model claim.
- Orbit: pins first, predicted candidates next, existing adaptive/frequent fallback. Smart search: only reorder within existing relevance tiers when enabled; unchanged exact-match/IME safety and blank/legacy sort. Refresh context when resumed and by minute while opted in. No change to native artwork or layout.
- Unit, persistence and ViewModel regression tests together with existing full final CI. Physical recommendation quality and timing still unmeasured.
