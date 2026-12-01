package dev.monolith.launcher.data

import java.time.ZoneId

internal const val MAX_VISIBLE_SHORTCUTS = 4
internal const val MAX_SHORTCUT_CANDIDATES = 32

internal data class ShortcutRecommendations(
    val shortcuts: List<AppTaskShortcut>,
    val recommendedIds: Set<String> = emptySet()
)

/** Reorder current Android-published actions only. Never infer an action or auto-launch.
 * Keep platform ordering for cold start and equal scores. Require repeated evidence.
 */
internal fun recommendAppShortcuts(
    appId: String,
    candidates: List<AppTaskShortcut>,
    events: List<LaunchEvent>,
    now: Long,
    zone: ZoneId = ZoneId.systemDefault()
): ShortcutRecommendations {
    val available = candidates.filter { it.id.isNotBlank() && it.label.isNotBlank() }
        .distinctBy { it.id }.take(MAX_SHORTCUT_CANDIDATES)
    val ids = available.mapTo(mutableSetOf()) { it.id }
    val history = retainLaunchEvents(events, now).filter {
        it.appId == appId && it.shortcutId != null && it.shortcutId in ids
    }.groupBy { it.shortcutId }
    val slot = localTimeSlot(now, zone)
    val scores = available.associate { action ->
        val uses = history[action.id].orEmpty()
        val score = if (uses.size < 2) 0 else
            uses.size.coerceAtMost(12) +
                2 * uses.count { it.timeSlot == slot }.coerceAtMost(6) +
                (if (now - uses.last().atMillis <= 24L * 60 * 60 * 1000) 2 else 0)
        action.id to score
    }
    val ordered = available.sortedByDescending { scores[it.id] ?: 0 }.take(MAX_VISIBLE_SHORTCUTS)
    return ShortcutRecommendations(ordered, ordered.filter { (scores[it.id] ?: 0) > 0 }
        .mapTo(mutableSetOf()) { it.id })
}
