package dev.monolith.launcher.ui

import dev.monolith.launcher.data.AppSort
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LaunchStats
import dev.monolith.launcher.data.chooseRecentlyOpenedApps
import java.util.Locale

internal data class DrawerLetterTarget(val label: String, val index: Int)

/** Use actual current grid indices, never a separately sorted copy of the list. */
internal fun drawerLetterTargets(apps: List<LaunchableApp>, sort: AppSort): List<DrawerLetterTarget> {
    if (sort != AppSort.A_Z && sort != AppSort.Z_A) return emptyList()
    val seen = mutableSetOf<String>()
    return apps.mapIndexedNotNull { index, app ->
        val text = app.label.trimStart()
        val cp = if (text.isEmpty()) -1 else text.codePointAt(0)
        val letter = if (cp >= 0 && Character.isLetter(cp))
            String(Character.toChars(cp)).uppercase(Locale.ROOT) else "#"
        if (seen.add(letter)) DrawerLetterTarget(letter, index) else null
    }
}

internal fun lastVisibleDrawerApp(apps: List<LaunchableApp>, stats: Map<String, LaunchStats>): LaunchableApp? =
    chooseRecentlyOpenedApps(apps, stats = stats, limit = 1).firstOrNull()

/** Keep the six-item warmup limit, and at least three ordinary slots where available.
 * The input is already the current visible catalog; no hidden or removed apps are added.
 */
internal fun drawerWarmupCandidates(apps: List<LaunchableApp>, scores: Map<String, Int>): List<LaunchableApp> {
    val predicted = apps.asSequence().filter { (scores[it.id] ?: 0) > 0 }
        .distinctBy { it.id }.sortedByDescending { scores[it.id] ?: 0 }.take(3).toList()
    return (predicted + apps).distinctBy { it.id }.take(6)
}
