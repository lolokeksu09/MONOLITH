package dev.monolith.launcher.data

/** Query-independent evidence from repeated successful smart-search selections.
 * Keep the original time/session scores; add at most 12 points per visible app
 * after two selections. Only the drawer's existing relevance tiers use this map.
 */
internal fun adaptiveSearchScores(
    general: Map<String, Int>, events: List<LaunchEvent>, now: Long,
    hiddenIds: Set<String> = emptySet()
): Map<String, Int> {
    val counts = retainLaunchEvents(events, now).asSequence()
        .filter { it.fromSearch && it.shortcutId == null && it.appId !in hiddenIds }
        .groupingBy { it.appId }.eachCount()
    val result = general.filterKeys { it !in hiddenIds }.toMutableMap()
    counts.forEach { (id, count) ->
        if (count >= 2) result[id] = (result[id] ?: 0) + 2 * count.coerceAtMost(6)
    }
    return result
}
