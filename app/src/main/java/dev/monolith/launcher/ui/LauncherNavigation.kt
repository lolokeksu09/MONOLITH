package dev.monolith.launcher.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.listSaver
import dev.monolith.launcher.data.LaunchableApp

internal enum class Screen { HOME, ALL_APPS, SETTINGS, ORBIT_APPS, HIDDEN_APPS }

/** Return to the parent settings screen instead of unexpectedly jumping HOME. */
internal fun destinationOnBack(screen: Screen, settingsOrigin: Screen): Screen = when (screen) {
    Screen.ORBIT_APPS, Screen.HIDDEN_APPS -> Screen.SETTINGS
    Screen.SETTINGS -> if (settingsOrigin == Screen.ALL_APPS) Screen.ALL_APPS else Screen.HOME
    Screen.ALL_APPS -> Screen.HOME
    Screen.HOME -> Screen.HOME
}


/** Composition-owned navigation and related input/dialog state; never persisted to app storage. */
internal class LauncherNavigation(
    initialScreen: Screen = Screen.HOME,
    initialSettingsOrigin: Screen = Screen.HOME,
    initialQuery: String = "",
    initialOrbitQuery: String = "",
    initialPinnedOnly: Boolean = false,
    initialConfirmHistory: Boolean = false
) {
    var screen by mutableStateOf(initialScreen)
        private set
    var settingsOrigin by mutableStateOf(initialSettingsOrigin)
        private set
    var query by mutableStateOf(initialQuery)
        private set
    var orbitQuery by mutableStateOf(initialOrbitQuery)
        private set
    var orbitPinnedOnly by mutableStateOf(initialPinnedOnly)
        private set
    var confirmClearLaunchHistory by mutableStateOf(initialConfirmHistory)
        private set
    // App-action sheets were transient before the refactor and remain so.
    var selectedApp by mutableStateOf<LaunchableApp?>(null)
        private set

    fun updateQuery(value: String) { query = value }
    fun updateOrbitQuery(value: String) { orbitQuery = value }
    fun updatePinnedOnly(value: Boolean) { orbitPinnedOnly = value }

    fun openDrawer() {
        screen = Screen.ALL_APPS
        query = ""
    }

    fun openSettings(origin: Screen) {
        settingsOrigin = origin
        screen = Screen.SETTINGS
    }

    fun openOrbitSettings() {
        orbitQuery = ""
        screen = Screen.ORBIT_APPS
    }

    fun openHiddenSettings() { screen = Screen.HIDDEN_APPS }

    fun back() {
        screen = destinationOnBack(screen, settingsOrigin)
        if (screen == Screen.HOME) query = ""
    }

    fun settingsBack() { screen = destinationOnBack(Screen.SETTINGS, settingsOrigin) }
    fun settingsHome() { returnHome() }
    fun finishSettingsPage() { screen = Screen.SETTINGS }

    fun drawerBack() {
        screen = Screen.HOME
        query = ""
    }

    fun returnHome() {
        drawerBack()
        selectedApp = null
        confirmClearLaunchHistory = false
    }

    fun showAppActions(app: LaunchableApp) { selectedApp = app }
    fun dismissAppActions() { selectedApp = null }
    fun showHistoryConfirmation() { confirmClearLaunchHistory = true }
    fun dismissHistoryConfirmation() { confirmClearLaunchHistory = false }

    companion object {
        val saver = listSaver<LauncherNavigation, String>(
            save = { state ->
                listOf(
                    state.screen.name, state.settingsOrigin.name, state.query,
                    state.orbitQuery, state.orbitPinnedOnly.toString(),
                    state.confirmClearLaunchHistory.toString()
                )
            },
            restore = { values ->
                LauncherNavigation(
                    initialScreen = Screen.valueOf(values[0]),
                    initialSettingsOrigin = Screen.valueOf(values[1]),
                    initialQuery = values[2],
                    initialOrbitQuery = values[3],
                    initialPinnedOnly = values[4].toBoolean(),
                    initialConfirmHistory = values[5].toBoolean()
                )
            }
        )
    }
}
