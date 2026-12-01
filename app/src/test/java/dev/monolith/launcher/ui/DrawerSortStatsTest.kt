package dev.monolith.launcher.ui

import dev.monolith.launcher.data.AppSort
import dev.monolith.launcher.data.DrawerProjectionRequest
import dev.monolith.launcher.data.LaunchStats
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.projectDrawerApps
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class DrawerSortStatsTest {
    @Test fun projectionKeepsSortAndRelevanceWhileIgnoringIrrelevantStats() {
        val apps = listOf(LaunchableApp("a/Main", "Mail A", "a", "Main", 5),
            LaunchableApp("b/Main", "Mail B", "b", "Main", 10))
        val stats = mapOf(apps[0].id to LaunchStats(10, 10), apps[1].id to LaunchStats(1, 20))
        for (sort in AppSort.entries) {
            val selected = drawerSortStats(sort, stats)
            if (sort == AppSort.FREQUENT || sort == AppSort.LAST_OPENED)
                assertSame(stats, selected)
            else assertEquals(emptyMap<String, LaunchStats>(), selected)
            for (query in listOf("", "mail")) for (smart in listOf(false, true)) {
                val input = DrawerProjectionRequest(apps, emptySet(), query, true, sort, stats,
                    Locale.ENGLISH, smartSearch = smart, intelligenceScores = mapOf(apps[1].id to 5))
                assertEquals(projectDrawerApps(input), projectDrawerApps(input.copy(stats = selected)))
            }
        }
    }
}
