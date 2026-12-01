# Reliability & Performance — batch B (#96)

Base `f93b89a26d8c03bd314e792f6e69642d1c545cbc` includes the passing Reliability A patch.

Source evidence: DrawerProjectionRequest included all stats even for A_Z/Z_A/installation sorts, where comparators never use them. A new request resets DrawerScreen scroll and recomputes matching; recent navigation actually needs current stats. Scope the projection inputs to usage sorts, pass recent stats separately, preserve search relevance and identity guard. Test both result parity and scroll retention/current recent action.

The process-wide LRU previously relied on Activity.onStop and legacy onLowMemory. Android documentation recommends UI_HIDDEN/BACKGROUND (https://developer.android.com/topic/performance/memory/manage-app-memory); older running-pressure levels remain handled for minSdk26. A process-level Application callback applies shrink-only budgets even without Activity. Activity stop cannot grow a prior 2MiB budget to 4MiB; only foreground memory check can grow it. Do not recycle visible bitmaps. Retain the existing 8/4/2MiB budgets and speculative warmup guards.

Bound generation metadata by 512 distinct changed packages per epoch. Rollover invalidates all generations, in-flight cache publications and existing retained art; ordinary package changes remain scoped. This deliberately trades a rare full refresh for bounded metadata instead of unsafe generation removal. Test old-flight rejection and pressure precedence.

Final CI only. No actual device connection/profiling, PSS/frame measurements, or stable acceptance in this patch. Native icons, signing, data and design unchanged. No new dependency. Follow existing QA collector for actual measurements.
