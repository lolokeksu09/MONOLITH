package dev.monolith.launcher.data

import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartShortcutsTest {
    private val now = Instant.parse("2026-12-01T09:00:00Z").toEpochMilli()
    private val zone = ZoneOffset.UTC
    private val app = "pkg/Main"
    private val actions = (1..6).map { AppTaskShortcut("s$it", "Action $it") }
    private fun use(id: String?, minutesAgo: Long, slot: Int = 1, owner: String = app) =
        LaunchEvent(owner, now - minutesAgo * 60_000L, slot, id)

    @Test fun repeatedAvailableActionCanMoveAheadOfPlatformTopFour() {
        val result = recommendAppShortcuts(app, actions,
            listOf(use("s6", 1), use("s6", 2)), now, zone)
        assertEquals(listOf(actions[5], actions[0], actions[1], actions[2]), result.shortcuts)
        assertEquals(setOf("s6"), result.recommendedIds)
    }

    @Test fun currentTimeAndRecentEvidenceBreakFrequencyTies() {
        val result = recommendAppShortcuts(app, actions, listOf(
            use("s2", 1500, 3), use("s2", 1600, 3),
            use("s3", 60), use("s3", 120)), now, zone)
        assertEquals(listOf(actions[2], actions[1], actions[0], actions[3]), result.shortcuts)
        assertEquals(setOf("s2", "s3"), result.recommendedIds)
    }

    @Test fun singleUseOtherAppExpiredAndUnavailableActionsNeverPromote() {
        val result = recommendAppShortcuts(app, actions, listOf(
            use("s5", 1), use("s6", 2, owner = "other/Main"),
            use("s6", 3, owner = "other/Main"), use("gone", 4), use("gone", 5),
            use("s4", 50_000), use("s4", 50_001), use(null, 1), use(null, 2)), now, zone)
        assertEquals(actions.take(4), result.shortcuts)
        assertTrue(result.recommendedIds.isEmpty())
        assertEquals(actions.take(4), recommendAppShortcuts(app, actions, emptyList(), now, zone).shortcuts)
        assertTrue(recommendAppShortcuts(app, emptyList(), listOf(use("s6", 1), use("s6", 2)),
            now, zone).shortcuts.isEmpty())
    }

    @Test fun limitsDuplicatesAndKeepsStablePlatformTieOrder() {
        val result = recommendAppShortcuts(app, listOf(actions[0], actions[0]) + actions,
            listOf(use("s3", 1), use("s3", 2), use("s2", 3), use("s2", 4)), now, zone)
        assertEquals(listOf(actions[1], actions[2], actions[0], actions[3]), result.shortcuts)
    }
}
