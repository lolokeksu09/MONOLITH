package dev.monolith.launcher.data

/**
 * The Reference orbit contains chosen shortcuts first, then the most-used installed
 * applications. Hidden apps never leak into home shortcuts, even if pinned earlier.
 */
fun chooseReferenceApps(
    apps: List<LaunchableApp>,
    hiddenIds: Set<String> = emptySet(),
    stats: Map<String, LaunchStats> = emptyMap(),
    limit: Int = ORBIT_CAPACITY,
    favoriteIds: List<String> = emptyList(),
    adaptive: Boolean = false,
    intelligenceScores: Map<String, Int> = emptyMap()
): List<LaunchableApp> {
    val capacity = limit.coerceIn(0, ORBIT_CAPACITY)
    if (capacity == 0) return emptyList()
    val installed = filterHiddenApps(apps, hiddenIds)
    val byId = installed.associateBy { it.id }
    val priority = normalizeOrbitFavorites(favoriteIds).mapNotNull(byId::get).take(capacity)
    if (priority.size == capacity) return priority
    val usedIds = priority.mapTo(mutableSetOf()) { it.id }
    val candidates = installed.filterNot { it.id in usedIds }
    val slots = capacity - priority.size
    val predicted = sortApps(candidates.filter { (intelligenceScores[it.id] ?: 0) > 0 },
        AppSort.FREQUENT, stats).sortedByDescending { intelligenceScores[it.id] ?: 0 }
        .take(slots)
    val predictedIds = predicted.mapTo(mutableSetOf()) { it.id }
    val fallback = candidates.filterNot { it.id in predictedIds }
    val remaining = if (adaptive) adaptiveOrbitApps(fallback, stats, slots - predicted.size)
        else topSortedApps(fallback, AppSort.FREQUENT, slots - predicted.size, stats)
    return priority + predicted + remaining
}

/**
 * Editorial shows actual apps recently launched through MONOLITH, never inferred
 * device-wide usage. A zero or absent timestamp is not evidence of recent use.
 * The caller may fall back to its current quick-access list on a fresh install.
 */
fun chooseRecentlyOpenedApps(
    apps: List<LaunchableApp>,
    hiddenIds: Set<String> = emptySet(),
    stats: Map<String, LaunchStats> = emptyMap(),
    limit: Int = 8
): List<LaunchableApp> {
    val eligible = filterHiddenApps(apps, hiddenIds)
        .distinctBy { it.id }
        .filter { (stats[it.id]?.lastOpened ?: 0L) > 0L }
    return topSortedApps(eligible, AppSort.LAST_OPENED, limit.coerceIn(0, 8), stats)
}
