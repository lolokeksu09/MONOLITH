# Adaptive Search 2.0 — audit #96 batch C

Base c315b110 includes Reliability and Performance. Use the existing opt-in Intelligence event store (128 events, 30 days), with one optional fromSearch boolean, absent by default for legacy events. No separate database, query text/hash, network, or permissions.

Route only published nonblank settled search tile selection and unique literal IME result through the search launch callback. The Activity shares one launch/failure path; ViewModel records provenance only after a successful dispatch, with Intelligence, smart search and visible-app checks. Ordinary tile, Orbit, quick navigation, app action sheet and shortcuts remain ordinary launch paths. Disabling smart search suppresses new search attribution and scoring; disabling Intelligence or clearing history clears learned events. Historical search provenance stays in the same bounded history while smart search alone is disabled.

Scoring choice: at least two search selections, +2 per selection capped at +12, additive to existing general Intelligence score. Apply only within preexisting relevance tiers, never change literal IME safety, hidden exclusions, unfiltered sorting or Orbit/shortcut scores. This is query-independent preference learning, not learning of specific query-to-app associations. No performance/accuracy measurement or actual hardware validation claimed.

Regression tests: legacy/new event roundtrip, successful versus failed/hidden/disabled paths, clear, score bounds and relevance parity, Compose tile vs IME vs unfiltered selection. One final CI per owner preference; no separate pre-fix run.
