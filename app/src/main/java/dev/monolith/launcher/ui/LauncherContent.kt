package dev.monolith.launcher.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import dev.monolith.launcher.data.LaunchEvent
import dev.monolith.launcher.data.launchIntelligenceScores
import dev.monolith.launcher.data.adaptiveSearchScores
import kotlinx.coroutines.delay
import dev.monolith.launcher.data.AppSort
import dev.monolith.launcher.data.DrawerProjectionRequest
import dev.monolith.launcher.data.DrawerProjectionResult
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LaunchStats
import dev.monolith.launcher.data.LauncherPreferences
import dev.monolith.launcher.data.SmartAppIndexCache
import dev.monolith.launcher.data.filterApps
import dev.monolith.launcher.data.chooseReferenceApps
import dev.monolith.launcher.data.chooseRecentlyOpenedApps
import dev.monolith.launcher.data.matchingDrawerApps
import dev.monolith.launcher.data.projectDrawerApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * While the input is debouncing, never render a catalog calculated for another query.
 * The blank-query path still clears immediately without waiting for debounce.
 */
internal fun drawerQueryIsSettling(
    query: String,
    settledQuery: String,
    searchEnabled: Boolean
): Boolean = searchEnabled && query != settledQuery

/** Launch a unique current search result only; never choose a stale or ambiguous app. */
internal fun singleDrawerImeMatch(
    query: String,
    settledQuery: String,
    searchEnabled: Boolean,
    visibleApps: List<LaunchableApp>?
): LaunchableApp? =
    if (searchEnabled && query.isNotBlank() && query == settledQuery)
        visibleApps?.singleOrNull()?.takeIf { candidate ->
            // A transliteration/keyboard-layout/initials guess is never an implicit launch.
            filterApps(listOf(candidate), query).isNotEmpty()
        }
    else null

/** Only usage-based sorting consumes aggregate launch statistics.
 * Recent navigation still receives the complete current statistics independently.
 */
internal fun drawerSortStats(sort: AppSort, stats: Map<String, LaunchStats>): Map<String, LaunchStats> =
    when (sort) {
        AppSort.FREQUENT, AppSort.LAST_OPENED -> stats
        AppSort.A_Z, AppSort.Z_A, AppSort.INSTALLED_NEWEST, AppSort.INSTALLED_OLDEST -> emptyMap()
    }

internal data class LauncherContent(
    val drawerRequest: DrawerProjectionRequest,
    val visibleApps: List<LaunchableApp>?,
    val referenceApps: List<LaunchableApp>,
    val editorialApps: List<LaunchableApp>,
    val editorialIsRecent: Boolean,
    val intelligenceScores: Map<String, Int>
)

/** Derive display content without owning navigation or persistent launcher data. */
@Composable
internal fun rememberLauncherContent(
    apps: List<LaunchableApp>,
    preferences: LauncherPreferences,
    launchStats: Map<String, LaunchStats>,
    hiddenApps: Set<String>,
    orbitFavorites: List<String>,
    query: String,
    debouncedQuery: String,
    intelligenceEvents: List<LaunchEvent> = emptyList(),
    screen: Screen = Screen.ALL_APPS
): LauncherContent {
    // Unicode collation and full-catalog sorting happen away from the UI thread.
    // The retained result from a previous effect is never displayed when the
    // request changes (especially after an app becomes hidden).
    val locale = Locale.getDefault()
    val owner = LocalLifecycleOwner.current
    val now by produceState(System.currentTimeMillis(), owner, preferences.launchIntelligence) {
        if (preferences.launchIntelligence) {
            owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    value = System.currentTimeMillis()
                    delay(60_000L - Math.floorMod(value, 60_000L))
                }
            }
        }
    }
    val intelligenceScores = remember(preferences.launchIntelligence, intelligenceEvents, hiddenApps, now) {
        if (preferences.launchIntelligence)
            // New successful launch events may arrive between minute ticks.
            // Read the current clock on event changes rather than filtering a new event
            // against an older tick timestamp.
            launchIntelligenceScores(intelligenceEvents, System.currentTimeMillis(), hiddenApps)
        else emptyMap()
    }
    val searchScores = remember(preferences.launchIntelligence, preferences.smartDrawerSearch,
        preferences.showDrawerSearch, debouncedQuery.isNotBlank(), intelligenceEvents,
        hiddenApps, intelligenceScores, now) {
        if (preferences.launchIntelligence && preferences.smartDrawerSearch &&
            preferences.showDrawerSearch && debouncedQuery.isNotBlank())
            adaptiveSearchScores(intelligenceScores, intelligenceEvents, System.currentTimeMillis(), hiddenApps)
        else emptyMap()
    }
    val projectionStats = drawerSortStats(preferences.appSort, launchStats)
    val drawerRequest = remember(
        apps, hiddenApps, debouncedQuery, preferences.showDrawerSearch,
        preferences.appSort, projectionStats, locale, preferences.smartDrawerSearch, searchScores
    ) {
        DrawerProjectionRequest(
            apps = apps,
            hiddenIds = hiddenApps,
            settledQuery = debouncedQuery,
            searchEnabled = preferences.showDrawerSearch,
            sort = preferences.appSort,
            stats = projectionStats,
            locale = locale,
            smartSearch = preferences.smartDrawerSearch,
            intelligenceScores = searchScores
        )
    }
    // A single index owner for this composition; no process-wide catalog or query history.
    val searchIndex = remember(preferences.smartDrawerSearch, preferences.showDrawerSearch) {
        SmartAppIndexCache()
    }
    val preparation = drawerPreparation(screen)
    val drawerResult by produceState<DrawerProjectionResult?>(null, drawerRequest, searchIndex, preparation) {
        // A ready result stays reusable across navigation. On HOME, let the
        // first frame proceed before speculative work; settings need no projection.
        if (preparation == DrawerPreparation.NONE || value?.request === drawerRequest)
            return@produceState
        if (preparation == DrawerPreparation.AFTER_FRAME) withFrameNanos { }
        val matched = withContext(Dispatchers.Default) {
            projectDrawerApps(drawerRequest, searchIndex)
        }
        value = DrawerProjectionResult(drawerRequest, matched)
    }
    val visibleApps = if (drawerQueryIsSettling(
            query, debouncedQuery, preferences.showDrawerSearch
        )) null else matchingDrawerApps(drawerRequest, drawerResult)
    val referenceApps = remember(
        apps, hiddenApps, launchStats, orbitFavorites, preferences.orbitDensity,
        preferences.adaptiveOrbit, intelligenceScores
    ) {
        chooseReferenceApps(
            apps = apps,
            hiddenIds = hiddenApps,
            stats = launchStats,
            limit = preferences.orbitDensity,
            favoriteIds = orbitFavorites,
            adaptive = preferences.adaptiveOrbit,
            intelligenceScores = intelligenceScores
        )
    }
    // Editorial uses real launcher-local recent activity; Orbit retains its
    // saved favorites and frequent-app fallback. No Android usage permission.
    val recentEditorialApps = remember(apps, hiddenApps, launchStats) {
        chooseRecentlyOpenedApps(apps, hiddenApps, launchStats)
    }
    val editorialApps = recentEditorialApps.ifEmpty { referenceApps }
    return LauncherContent(
        drawerRequest = drawerRequest,
        visibleApps = visibleApps,
        referenceApps = referenceApps,
        editorialApps = editorialApps,
        editorialIsRecent = recentEditorialApps.isNotEmpty(),
        intelligenceScores = intelligenceScores
    )
}
