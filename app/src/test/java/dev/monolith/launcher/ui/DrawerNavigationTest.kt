package dev.monolith.launcher.ui

import dev.monolith.launcher.data.AppSort
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LaunchStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DrawerNavigationTest {
    private fun app(id: String, label: String = id) =
        LaunchableApp(id, label, "pkg.$id", "Main")

    @Test fun letterTargetsFollowCurrentGridOrderAndHandleUnicodeAndNumbers() {
        val apps = listOf(app("1", "123"), app("2", "Alpha"), app("3", "Another"),
            app("4", "Яндекс"), app("5", "ёж"), app("6", "  "),
            app("7", "𐐀pp"))
        assertEquals(listOf(DrawerLetterTarget("#", 0), DrawerLetterTarget("A", 1),
            DrawerLetterTarget("Я", 3), DrawerLetterTarget("Ё", 4), DrawerLetterTarget("𐐀", 6)),
            drawerLetterTargets(apps, AppSort.A_Z))
        assertEquals(0, drawerLetterTargets(apps.reversed(), AppSort.Z_A).first().index)
        assertEquals(emptyList<DrawerLetterTarget>(), drawerLetterTargets(apps, AppSort.FREQUENT))
    }

    @Test fun lastAppUsesActualVisibleSuccessfulLaunchesOnly() {
        val a = app("a")
        val b = app("b")
        val stats = mapOf("a" to LaunchStats(100, 1), "b" to LaunchStats(1, 2),
            "hidden" to LaunchStats(100, 3))
        assertEquals(b, lastVisibleDrawerApp(listOf(a, b), stats))
        assertEquals(a, lastVisibleDrawerApp(listOf(a), stats))
        assertNull(lastVisibleDrawerApp(listOf(a, b), emptyMap()))
    }

    @Test fun warmupRemainsBoundedUsesPredictionsAndNeverIntroducesOtherApps() {
        val apps = (1..12).map { app("app$it") }
        val scores = mapOf("app12" to 10, "app10" to 8, "app8" to 4, "app7" to 2,
            "hidden" to 100)
        assertEquals(listOf(apps[11], apps[9], apps[7], apps[0], apps[1], apps[2]),
            drawerWarmupCandidates(apps, scores))
        assertEquals(apps.take(6), drawerWarmupCandidates(apps, emptyMap()))
        assertEquals(emptyList<LaunchableApp>(), drawerWarmupCandidates(emptyList(), scores))
    }
}
