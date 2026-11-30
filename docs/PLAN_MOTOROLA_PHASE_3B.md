# Phase 3B — smart search and adaptive Orbit

Independent implementation inspired by launcher search and suggestions, not a port of proprietary Motorola code.

Owner authorized phase 3 after reporting v0.25.1-beta.561 working. This is general owner acceptance, not independent evidence for every physical checklist.

- Two new opt-in settings, default false on upgrades; existing search, order, icon and storage contracts preserved.
- Smart drawer search ranks exact labels, prefixes, word prefixes, substrings, package matches, initials, transliteration and RU/EN keyboard-layout corrections. Existing sort is the tie-break inside a relevance tier. Hidden apps filtered first; disabled search still returns the unfiltered catalog. Alias-only unique matches require explicit tap, not IME auto-launch. Existing debounce, off-main projection and request identity retained.
- Adaptive Orbit preserves pins, excludes hidden apps, fills free slots by reciprocal-rank blend (60% recent / 40% frequent) of up to 32 candidates per signal, then uses the existing frequent fallback. No new usage collection, permissions or time-of-day inference. Editorial remains unchanged.
- Tests: search ranking, both layouts, transliteration, initials, hidden/disabled/legacy paths, IME safety, pins, deterministic bounded recommendation and real preference persistence. Pre-fix execution not performed. Exact-head CI and device QA required. No latency or accuracy benchmark claim.
