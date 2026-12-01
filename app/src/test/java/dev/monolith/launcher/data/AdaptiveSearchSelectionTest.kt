package dev.monolith.launcher.data

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class AdaptiveSearchSelectionTest {
    private val now = 1_800_000_000_000L
    private fun event(id: String, search: Boolean = true, shortcut: String? = null,
        age: Long = 1L) = LaunchEvent(id, now - age, 1, shortcut, fromSearch = search)

    @Test fun repeatedSelectionsBoundBoostAndRejectOrdinaryHiddenExpiredAndShortcutEvents() {
        val events = List(20) { event("chosen") } + listOf(
            event("once"), event("ordinary", false), event("ordinary", false),
            event("hidden"), event("hidden"), event("shortcut", shortcut = "x"),
            event("shortcut", shortcut = "x"), event("expired", age = INTELLIGENCE_WINDOW_MS + 1),
            event("expired", age = INTELLIGENCE_WINDOW_MS + 1), event("future", age = -1),
            event("future", age = -1))
        assertEquals(mapOf("chosen" to 15, "other" to 2), adaptiveSearchScores(
            mapOf("chosen" to 3, "other" to 2, "hidden" to 9), events, now, setOf("hidden")))
    }

    @Test fun repeatedSelectionsOnlyChangeOrderWithinExistingRelevanceTier() {
        val exact = LaunchableApp("exact", "Mail", "pkg.exact", "Main")
        val alpha = LaunchableApp("alpha", "Mail A", "pkg.alpha", "Main")
        val beta = LaunchableApp("beta", "Mail B", "pkg.beta", "Main")
        val scores = adaptiveSearchScores(emptyMap(), listOf(event(beta.id), event(beta.id)), now)
        val req = DrawerProjectionRequest(listOf(beta, alpha, exact), emptySet(), "mail", true,
            AppSort.A_Z, emptyMap(), Locale.ENGLISH, smartSearch = true, intelligenceScores = scores)
        assertEquals(listOf(exact, beta, alpha), projectDrawerApps(req))
        assertEquals(listOf(exact, alpha, beta), projectDrawerApps(req.copy(smartSearch = false)))
        assertEquals(listOf(exact, alpha, beta), projectDrawerApps(req.copy(settledQuery = "")))
        assertEquals(listOf(exact, alpha), projectDrawerApps(req.copy(hiddenIds = setOf(beta.id))))
    }
}
