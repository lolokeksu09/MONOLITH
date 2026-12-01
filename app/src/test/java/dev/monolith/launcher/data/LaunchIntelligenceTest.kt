package dev.monolith.launcher.data

import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LaunchIntelligenceTest {
    private val zone = ZoneOffset.UTC
    private val now = Instant.parse("2026-11-30T09:00:00Z").toEpochMilli()
    private fun app(id: String, label: String = id) = LaunchableApp(id, label, "pkg.$id", "Main")
    private fun event(id: String, minutesAgo: Long, slot: Int = 1) =
        LaunchEvent(id, now - minutesAgo * 60_000L, slot)

    @Test fun learnsTimeOnlyWithRepeatedEvidence() {
        val history = listOf(event("morning", 1440), event("morning", 2880),
            event("night", 1440, 3), event("night", 2880, 3), event("once", 60))
        assertEquals(mapOf("morning" to 2), launchIntelligenceScores(history, now, zone = zone))
        assertEquals(emptyMap<String, Int>(), launchIntelligenceScores(history, now,
            setOf("morning"), zone))
    }

    @Test fun learnsAdjacentSessionSequencesWithoutBridgingHiddenOrLongGaps() {
        val history = listOf(event("a", 1450, 0), event("b", 1449, 0),
            event("a", 2900, 0), event("b", 2899, 0),
            event("a", 100, 0), event("c", 30, 0), event("a", 1, 0))
        assertEquals(mapOf("b" to 8), launchIntelligenceScores(history, now, zone = zone))
        assertTrue(launchIntelligenceScores(history, now, setOf("b"), zone).isEmpty())
        assertTrue(launchIntelligenceScores(history, now + 21 * 60_000L, zone = zone).isEmpty())
        assertTrue(launchIntelligenceScores(history + event("hidden", 0, 0), now,
            setOf("hidden"), zone).isEmpty())
    }

    @Test fun hiddenDispatchBreaksAdjacencyWithoutAddingHistoryOrChangingTimeCounts() {
        val history = listOf(event("a", 1450, 0), event("b", 1449, 0),
            event("a", 2900, 0), event("b", 2899, 0), event("a", 1, 0))
        assertEquals(mapOf("b" to 8), launchIntelligenceScores(history, now, zone = zone))
        val broken = breakLaunchSession(history, now)
        assertEquals(history.size, broken.size)
        assertEquals(retainLaunchEvents(history, now).map { it.appId }, broken.map { it.appId })
        assertTrue(broken.last().endsSession)
        assertEquals(broken, breakLaunchSession(broken, now))
        assertTrue(launchIntelligenceScores(broken, now, zone = zone).isEmpty())
        val split = listOf(event("a", 1450, 0).copy(endsSession = true), event("b", 1449, 0),
            event("a", 2900, 0).copy(endsSession = true), event("b", 2899, 0), event("a", 1, 0))
        assertTrue(launchIntelligenceScores(split, now, zone = zone).isEmpty())
        val time = listOf(event("morning", 1440), event("morning", 1))
        assertEquals(mapOf("morning" to 2), launchIntelligenceScores(
            breakLaunchSession(time, now), now, zone = zone))
    }

    @Test fun eventsAreBoundedAndExpiredOrFutureEventsAreRejected() {
        val history = (0..199).map { event("app$it", it.toLong()) } +
            listOf(LaunchEvent("expired", now - INTELLIGENCE_WINDOW_MS - 1, 1),
                LaunchEvent("future", now + 1, 1))
        val kept = retainLaunchEvents(history, now)
        assertEquals(MAX_INTELLIGENCE_EVENTS, kept.size)
        assertEquals("app0", kept.last().appId)
        assertEquals(1, localTimeSlot(now, zone))
        assertEquals(kept, retainLaunchEvents(kept, now))
        assertEquals("new", appendLaunchEvent(kept, "new", now, zone).last().appId)
    }

    @Test fun predictionsRespectPinnedHiddenCapacityAndSearchRelevance() {
        val pinned = app("pin", "Pinned")
        val literal = app("a", "Mail")
        val prefix = app("b", "Mail B")
        val second = app("c", "Mail C")
        val hidden = app("h", "Mail Hidden")
        val catalog = listOf(pinned, literal, prefix, second, hidden)
        val scores = mapOf(second.id to 5, hidden.id to 50, prefix.id to 2)
        assertEquals(listOf(pinned, second, prefix), chooseReferenceApps(catalog, setOf(hidden.id),
            limit = 3, favoriteIds = listOf(pinned.id), intelligenceScores = scores))
        val req = DrawerProjectionRequest(catalog, setOf(hidden.id), "mail", true, AppSort.A_Z,
            emptyMap(), Locale.ENGLISH, smartSearch = true, intelligenceScores = scores)
        assertEquals(listOf(literal, second, prefix), projectDrawerApps(req))
        assertEquals(listOf(literal, prefix, second), projectDrawerApps(req.copy(smartSearch = false)))
    }
}
