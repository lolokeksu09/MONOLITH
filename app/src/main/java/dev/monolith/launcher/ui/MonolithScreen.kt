package dev.monolith.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.monolith.launcher.R
import dev.monolith.launcher.data.DrawerProjectionRequest
import dev.monolith.launcher.data.DrawerProjectionResult
import dev.monolith.launcher.data.projectDrawerApps
import dev.monolith.launcher.data.matchingDrawerApps
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LaunchStats
import dev.monolith.launcher.data.LauncherPreferences
import dev.monolith.launcher.data.chooseReferenceApps
import dev.monolith.launcher.data.chooseRecentlyOpenedApps
import dev.monolith.launcher.data.ORBIT_CAPACITY
import dev.monolith.launcher.data.toggleOrbitFavorite
import kotlinx.coroutines.delay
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
        visibleApps?.singleOrNull()
    else null

/** Reference HOME remains the only desktop. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonolithScreen(
    apps: List<LaunchableApp>,
    preferences: LauncherPreferences,
    homeRequestGeneration: Int,
    launchStats: Map<String, LaunchStats>,
    hiddenApps: Set<String>,
    orbitFavorites: List<String>,
    loading: Boolean,
    loadError: Boolean,
    isDefaultHome: Boolean,
    onRetry: () -> Unit,
    onMakeDefaultHome: () -> Unit,
    onLaunch: (LaunchableApp) -> Unit,
    onAppInfo: (LaunchableApp) -> Unit,
    onOrbitFavoritesChange: (List<String>) -> Unit,
    onPreferencesChange: (LauncherPreferences) -> Unit,
    onHideApp: (LaunchableApp) -> Unit,
    onUnhideApp: (LaunchableApp) -> Unit,
    onClearLaunchHistory: () -> Unit
) {
    val navigation = rememberSaveable(saver = LauncherNavigation.saver) { LauncherNavigation() }
    var debouncedQuery by rememberSaveable { mutableStateOf("") }
    val screen = navigation.screen
    val query = navigation.query
    val orbitQuery = navigation.orbitQuery
    val orbitPinnedOnly = navigation.orbitPinnedOnly
    val selectedApp = navigation.selectedApp
    // Unicode collation and full-catalog sorting happen away from the UI thread.
    // The retained result from a previous effect is never displayed when the
    // request changes (especially after an app becomes hidden).
    val locale = Locale.getDefault()
    val drawerRequest = remember(
        apps, hiddenApps, debouncedQuery, preferences.showDrawerSearch,
        preferences.appSort, launchStats, locale
    ) {
        DrawerProjectionRequest(
            apps = apps,
            hiddenIds = hiddenApps,
            settledQuery = debouncedQuery,
            searchEnabled = preferences.showDrawerSearch,
            sort = preferences.appSort,
            stats = launchStats,
            locale = locale
        )
    }
    val drawerResult by produceState<DrawerProjectionResult?>(null, drawerRequest) {
        val matched = withContext(Dispatchers.Default) {
            projectDrawerApps(drawerRequest)
        }
        value = DrawerProjectionResult(drawerRequest, matched)
    }
    val visibleApps = if (drawerQueryIsSettling(
            query, debouncedQuery, preferences.showDrawerSearch
        )) null else matchingDrawerApps(drawerRequest, drawerResult)
    val referenceApps = remember(
        apps, hiddenApps, launchStats, orbitFavorites, preferences.orbitDensity
    ) {
        chooseReferenceApps(
            apps = apps,
            hiddenIds = hiddenApps,
            stats = launchStats,
            limit = preferences.orbitDensity,
            favoriteIds = orbitFavorites
        )
    }
    // Editorial uses real launcher-local recent activity; Orbit retains its
    // saved favorites and frequent-app fallback. No Android usage permission.
    val recentEditorialApps = remember(apps, hiddenApps, launchStats) {
        chooseRecentlyOpenedApps(apps, hiddenApps, launchStats)
    }
    val editorialApps = recentEditorialApps.ifEmpty { referenceApps }

    val launchAndReturnHome: (LaunchableApp) -> Unit = { app ->
        navigation.returnHome()
        onLaunch(app)
    }

    LaunchedEffect(homeRequestGeneration) {
        if (homeRequestGeneration > 0) {
            navigation.returnHome()
        }
    }
    LaunchedEffect(preferences.showDrawerSearch) {
        if (!preferences.showDrawerSearch) navigation.updateQuery("")
    }
    // Only nonblank input is debounced. Clearing search must restore the full
    // catalog immediately; filtering and sorting run off the UI thread.
    LaunchedEffect(query) {
        if (query.isBlank()) {
            debouncedQuery = ""
        } else {
            delay(180)
            debouncedQuery = query
        }
    }
    // A visible action sheet owns Back until it is dismissed.
    BackHandler(enabled = screen != Screen.HOME && selectedApp == null) {
        navigation.back()
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Background, surface = Background, primary = Foreground,
        onPrimary = Background, onSurface = Foreground
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Background) {
            when (screen) {
                Screen.HOME -> ReferenceHome(
                    apps = referenceApps,
                    editorialApps = editorialApps,
                    editorialIsRecent = recentEditorialApps.isNotEmpty(),
                    iconStyle = preferences.appIconStyle,
                    homeRequestGeneration = homeRequestGeneration,
                    isDefaultHome = isDefaultHome,
                    loading = loading,
                    loadError = loadError,
                    onRetry = onRetry,
                    onLaunch = launchAndReturnHome,
                    onAppActions = navigation::showAppActions,
                    onAllApps = navigation::openDrawer,
                    onSettings = { navigation.openSettings(Screen.HOME) },
                    onMakeDefaultHome = onMakeDefaultHome
                )
                Screen.ALL_APPS -> DrawerScreen(
                    apps, visibleApps, drawerRequest, preferences, query, debouncedQuery,
                    loading, loadError, onRetry,
                    onBack = navigation::drawerBack,
                    onSettings = { navigation.openSettings(Screen.ALL_APPS) },
                    onQueryChange = navigation::updateQuery,
                    onPreferencesChange = onPreferencesChange,
                    launchAndReturnHome = launchAndReturnHome,
                    onAppActions = navigation::showAppActions
                )
                Screen.SETTINGS -> LauncherSettingsScreen(
                    preferences, hiddenApps, isDefaultHome, onPreferencesChange,
                    onBack = navigation::settingsBack,
                    onHome = navigation::settingsHome,
                    onOrbitSettings = navigation::openOrbitSettings,
                    onHiddenSettings = navigation::openHiddenSettings,
                    onClearHistory = navigation::showHistoryConfirmation,
                    onMakeDefaultHome = onMakeDefaultHome
                )
                Screen.ORBIT_APPS -> OrbitSettingsScreen(
                    apps, hiddenApps, orbitFavorites, orbitQuery, orbitPinnedOnly,
                    onQueryChange = navigation::updateOrbitQuery,
                    onPinnedOnlyChange = navigation::updatePinnedOnly,
                    onOrbitFavoritesChange = onOrbitFavoritesChange,
                    onDone = navigation::finishSettingsPage
                )
                Screen.HIDDEN_APPS -> HiddenAppsScreen(
                    apps, hiddenApps, onUnhideApp,
                    onDone = navigation::finishSettingsPage
                )
            }
        }

        if (navigation.confirmClearLaunchHistory) {
            AlertDialog(
                onDismissRequest = { navigation.dismissHistoryConfirmation() },
                title = { Text(stringResource(R.string.history_clear_title)) },
                text = { Text(stringResource(R.string.history_clear_explanation)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            navigation.dismissHistoryConfirmation()
                            onClearLaunchHistory()
                        }
                    ) {
                        Text(
                            stringResource(R.string.history_clear_confirm),
                            color = Color(0xFFE9A19A)
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { navigation.dismissHistoryConfirmation() }) {
                        Text(stringResource(R.string.cancel))
                    }
                },
                containerColor = Panel,
                titleContentColor = Foreground,
                textContentColor = Muted
            )
        }

        selectedApp?.let { app ->
            ModalBottomSheet(onDismissRequest = { navigation.dismissAppActions() }, containerColor = Panel) {
                Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 28.dp)) {
                    Text(app.label, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text(app.packageName, color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(16.dp))
                    TextButton(onClick = { launchAndReturnHome(app) }) {
                        Text(stringResource(R.string.open_app))
                    }
                    val pinnedToOrbit = app.id in orbitFavorites
                    TextButton(
                        enabled = pinnedToOrbit || orbitFavorites.size < ORBIT_CAPACITY,
                        onClick = {
                            onOrbitFavoritesChange(toggleOrbitFavorite(orbitFavorites, app.id))
                        }
                    ) {
                        Text(
                            stringResource(
                                if (pinnedToOrbit) R.string.reference_unpin_orbit
                                else R.string.reference_pin_orbit
                            )
                        )
                    }
                    Text(
                        stringResource(
                            if (!pinnedToOrbit && orbitFavorites.size == ORBIT_CAPACITY)
                                R.string.reference_orbit_full
                            else R.string.reference_selected_count,
                            orbitFavorites.size, ORBIT_CAPACITY
                        ),
                        modifier = Modifier.padding(start = 12.dp),
                        color = Muted, fontSize = 11.sp
                    )
                    TextButton(onClick = { navigation.dismissAppActions(); onAppInfo(app) }) {
                        Text(stringResource(R.string.app_info))
                    }
                    TextButton(onClick = { navigation.dismissAppActions(); onHideApp(app) }) {
                        Text(stringResource(R.string.hide_app))
                    }
                }
            }
        }
    }
}

