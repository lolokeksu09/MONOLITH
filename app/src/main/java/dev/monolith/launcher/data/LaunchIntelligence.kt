package dev.monolith.launcher.data

import java.time.Instant
import java.time.ZoneId

/** Only successful launcher-owned launches; no query text, content or device-wide usage. */
data class LaunchEvent(
    val appId: String, val atMillis: Long, val timeSlot: Int,
    val shortcutId: String? = null,
    val endsSession: Boolean = false,
    val fromSearch: Boolean = false
)

internal const val MAX_INTELLIGENCE_EVENTS = 128
internal const val INTELLIGENCE_WINDOW_MS = 30L * 24 * 60 * 60 * 1000
internal const val INTELLIGENCE_SESSION_MS = 20L * 60 * 1000

internal fun localTimeSlot(at: Long, zone: ZoneId = ZoneId.systemDefault()): Int =
    Instant.ofEpochMilli(at).atZone(zone).hour / 6

internal fun retainLaunchEvents(events: List<LaunchEvent>, now: Long): List<LaunchEvent> =
    events.filter {
        it.appId.isNotBlank() && it.appId.length <= 1024 && it.timeSlot in 0..3 &&
            it.atMillis > 0 && it.atMillis <= now && now - it.atMillis <= INTELLIGENCE_WINDOW_MS
    }.sortedBy { it.atMillis }.takeLast(MAX_INTELLIGENCE_EVENTS)

internal fun appendLaunchEvent(events: List<LaunchEvent>, appId: String, now: Long,
    zone: ZoneId = ZoneId.systemDefault(), shortcutId: String? = null,
    fromSearch: Boolean = false): List<LaunchEvent> =
    retainLaunchEvents(events + LaunchEvent(appId, now, localTimeSlot(now, zone),
        shortcutId?.takeIf { it.isNotBlank() && it.length <= 1024 },
        fromSearch = fromSearch && shortcutId == null), now)

/** Mark only the preceding visible event; do not record a hidden app ID,
 * shortcut ID, or timestamp. Persist the boundary across process recreation.
 */
internal fun breakLaunchSession(events: List<LaunchEvent>, now: Long): List<LaunchEvent> {
    val retained = retainLaunchEvents(events, now)
    val last = retained.lastOrNull() ?: return retained
    if (last.endsSession || now - last.atMillis > INTELLIGENCE_SESSION_MS) return retained
    return retained.dropLast(1) + last.copy(endsSession = true)
}

/** A positive recommendation needs repeated evidence, not just a single launch.
 * Four six-hour local-time buckets and adjacent launches in 20-minute sessions.
 * Transition evidence is weighted more strongly than time-of-day frequency.
 */
internal fun launchIntelligenceScores(events: List<LaunchEvent>, now: Long,
    hiddenIds: Set<String> = emptySet(), zone: ZoneId = ZoneId.systemDefault()): Map<String, Int> {
    val history = retainLaunchEvents(events, now)
    val slot = localTimeSlot(now, zone)
    val timeCounts = history.filter { it.timeSlot == slot && it.appId !in hiddenIds }
        .groupingBy { it.appId }.eachCount()
    val previous = history.lastOrNull()?.takeIf {
        !it.endsSession && now - it.atMillis <= INTELLIGENCE_SESSION_MS && it.appId !in hiddenIds
    }
    val transitions = if (previous == null) emptyMap() else history.zipWithNext()
        .filter { (from, to) ->
            !from.endsSession && from.appId == previous.appId && from.appId != to.appId &&
                to.appId !in hiddenIds && to.atMillis - from.atMillis <= INTELLIGENCE_SESSION_MS
        }.map { (_, to) -> to.appId }.groupingBy { it }.eachCount()
    return (timeCounts.keys + transitions.keys).associateWith { id ->
        val time = timeCounts[id] ?: 0
        val next = transitions[id] ?: 0
        (if (time >= 2) time.coerceAtMost(8) else 0) +
            (if (next >= 2) 4 * next.coerceAtMost(8) else 0)
    }.filterValues { it > 0 }
}
