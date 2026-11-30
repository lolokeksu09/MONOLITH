package dev.monolith.launcher.data

/** Blend recent and frequent local launch ranks, then retain the original fallback.
 * No wall-clock buckets, global usage permission, profile access or new history.
 * Candidate selection is bounded; pins and hidden IDs are handled by the caller.
 */
internal fun adaptiveOrbitApps(
    candidates: List<LaunchableApp>,
    stats: Map<String, LaunchStats>,
    limit: Int
): List<LaunchableApp> {
    if (limit <= 0) return emptyList()
    val eligible = candidates.distinctBy { it.id }.filter {
        val history = stats[it.id]
        history != null && history.count > 0 && history.lastOpened > 0
    }
    val frequent = topSortedApps(eligible, AppSort.FREQUENT, 32, stats)
    val recent = topSortedApps(eligible, AppSort.LAST_OPENED, 32, stats)
    val frequentRanks = frequent.mapIndexed { index, app -> app.id to index }.toMap()
    val recentRanks = recent.mapIndexed { index, app -> app.id to index }.toMap()
    fun score(app: LaunchableApp): Double =
        (frequentRanks[app.id]?.let { 0.4 / (it + 1) } ?: 0.0) +
            (recentRanks[app.id]?.let { 0.6 / (it + 1) } ?: 0.0)
    val ranked = (recent + frequent).distinctBy { it.id }
        .sortedWith(compareByDescending<LaunchableApp> { score(it) }.thenBy { it.id })
        .take(limit)
    if (ranked.size == limit) return ranked
    val chosen = ranked.mapTo(mutableSetOf()) { it.id }
    return ranked + topSortedApps(
        candidates.filterNot { it.id in chosen }, AppSort.FREQUENT, limit - ranked.size, stats
    )
}
