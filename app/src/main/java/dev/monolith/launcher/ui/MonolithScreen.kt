package dev.monolith.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.awaitCancellation
import dev.monolith.launcher.data.AppTaskShortcut
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LaunchStats
import dev.monolith.launcher.data.LaunchEvent
import dev.monolith.launcher.data.recommendAppShortcuts
import dev.monolith.launcher.data.LauncherPreferences
import kotlinx.coroutines.delay

/** Reference HOME remains the only desktop. */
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
    onClearLaunchHistory: () -> Unit,
    loadAppShortcuts: suspend (LaunchableApp) -> List<AppTaskShortcut> = { emptyList() },
    onLaunchShortcut: (LaunchableApp, AppTaskShortcut) -> Unit = { _, _ -> },
    intelligenceEvents: List<LaunchEvent> = emptyList(),
    onSearchLaunch: (LaunchableApp) -> Unit = onLaunch
) {
    val navigation = rememberSaveable(saver = LauncherNavigation.saver) { LauncherNavigation() }
    var debouncedQuery by rememberSaveable { mutableStateOf("") }
    val screen = navigation.screen
    val query = navigation.query
    val orbitQuery = navigation.orbitQuery
    val orbitPinnedOnly = navigation.orbitPinnedOnly
    val selectedApp = navigation.selectedApp
    // Resolve the transient selection against the authoritative current catalog.
    // A package refresh can remove, rename or hide an app while its sheet is open.
    val currentActionApp = remember(selectedApp, apps, hiddenApps) {
        selectedApp?.let { selected ->
            apps.firstOrNull { it.id == selected.id && it.id !in hiddenApps }
        }
    }
    LaunchedEffect(selectedApp, currentActionApp) {
        if (selectedApp != null && currentActionApp == null &&
            navigation.selectedApp == selectedApp) {
            navigation.dismissAppActions()
        }
    }
    val content = rememberLauncherContent(
        apps, preferences, launchStats, hiddenApps, orbitFavorites, query, debouncedQuery,
        intelligenceEvents, screen
    )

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
                Screen.HOME -> {
                    WarmDrawerIcons(
                        content.visibleApps.orEmpty(), preferences.appIconStyle,
                        content.intelligenceScores
                    )
                    ReferenceHome(
                    apps = content.referenceApps,
                    editorialApps = content.editorialApps,
                    editorialIsRecent = content.editorialIsRecent,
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
                    onMakeDefaultHome = onMakeDefaultHome,
                    homeSwipeGestures = preferences.homeSwipeGestures,
                    orbitHaptics = preferences.orbitHaptics,
                    motion = preferences.motion
                    )
                }
                Screen.ALL_APPS -> DrawerScreen(
                    apps, content.visibleApps, content.drawerRequest, preferences, query, debouncedQuery,
                    loading, loadError, onRetry,
                    onBack = navigation::drawerBack,
                    onSettings = { navigation.openSettings(Screen.ALL_APPS) },
                    onQueryChange = navigation::updateQuery,
                    onPreferencesChange = onPreferencesChange,
                    launchAndReturnHome = launchAndReturnHome,
                    onAppActions = navigation::showAppActions,
                    launchStats = launchStats,
                    onSearchLaunch = { app ->
                        navigation.returnHome()
                        onSearchLaunch(app)
                    }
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
            ClearLaunchHistoryDialog(
                onDismiss = navigation::dismissHistoryConfirmation,
                onConfirm = onClearLaunchHistory
            )
        }

        currentActionApp?.let { app ->
            val available = isDefaultHome
            val owner = LocalLifecycleOwner.current
            // A package can change its published actions without changing the app label/ID.
            val packageRevision by remember(app.packageName) {
                derivedStateOf { AppIconCache.revisionFor(app.packageName) }
            }
            val shortcutState = remember(app, available, preferences.launchIntelligence, packageRevision) {
                mutableStateOf(emptyList<AppTaskShortcut>())
            }
            LaunchedEffect(owner, app, available, preferences.launchIntelligence, packageRevision) {
                if (available) owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                    try {
                        shortcutState.value = loadAppShortcuts(app)
                        awaitCancellation()
                    } finally {
                        // Never carry actions from the previous foreground session.
                        shortcutState.value = emptyList()
                    }
                }
            }
            val shortcuts = shortcutState.value
            // Rank only freshly queried app-published actions; never render a historical
            // shortcut ID as an executable action. Scope history to the selected activity.
            val recommended = remember(app, available, shortcuts, intelligenceEvents,
                preferences.launchIntelligence) {
                recommendAppShortcuts(app.id, if (available) shortcuts else emptyList(),
                    if (preferences.launchIntelligence) intelligenceEvents else emptyList(),
                    System.currentTimeMillis())
            }
            LauncherAppActionsSheet(
                app = app,
                orbitFavorites = orbitFavorites,
                onOrbitFavoritesChange = onOrbitFavoritesChange,
                onLaunch = launchAndReturnHome,
                onAppInfo = onAppInfo,
                onHideApp = onHideApp,
                onDismiss = navigation::dismissAppActions,
                shortcuts = recommended.shortcuts,
                recommendedShortcutIds = recommended.recommendedIds,
                onLaunchShortcut = { shortcut ->
                    navigation.returnHome()
                    onLaunchShortcut(app, shortcut)
                }
            )
        }
    }
}
