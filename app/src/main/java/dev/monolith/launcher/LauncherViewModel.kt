package dev.monolith.launcher

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.monolith.launcher.data.AppCatalog
import dev.monolith.launcher.data.HiddenAppsStore
import dev.monolith.launcher.data.LaunchStats
import dev.monolith.launcher.data.LaunchStatsStore
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LauncherPreferences
import dev.monolith.launcher.data.LauncherSettingsStore
import dev.monolith.launcher.data.OrbitFavoritesStore
import dev.monolith.launcher.data.hideApp
import dev.monolith.launcher.data.normalizeOrbitFavorites
import dev.monolith.launcher.data.unhideApp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * A background catalog refresh may have captured stats before a successful app
 * launch or History Clear. Do not let that stale snapshot overwrite newer local
 * state. No persistence format or HOME behavior is changed.
 */
internal fun statsAfterCatalogRefresh(
    current: Map<String, LaunchStats>,
    refreshed: Map<String, LaunchStats>,
    revisionAtStart: Long,
    currentRevision: Long
): Map<String, LaunchStats> =
    if (revisionAtStart == currentRevision) refreshed else current


internal data class LauncherUiState(
    val apps: List<LaunchableApp> = emptyList(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val launchStats: Map<String, LaunchStats> = emptyMap(),
    val hiddenApps: Set<String> = emptySet(),
    val orbitFavorites: List<String> = emptyList(),
    val loading: Boolean = true,
    val loadError: Boolean = false
)

/** Owns launcher data and refresh jobs; HOME role, intents and UI effects stay in Activity. */
internal class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val catalog = AppCatalog(application)
    private val settingsStore = LauncherSettingsStore(application)
    private val statsStore = LaunchStatsStore(application)
    private val hiddenStore = HiddenAppsStore(application)
    private val orbitStore = OrbitFavoritesStore(application)

    private val _state = MutableStateFlow(
        LauncherUiState(
            preferences = settingsStore.read(),
            hiddenApps = hiddenStore.read(),
            orbitFavorites = orbitStore.read()
        )
    )
    val state: StateFlow<LauncherUiState> = _state.asStateFlow()

    private var refreshJob: Job? = null
    // State mutations and revision increments are confined to the main thread.
    private var statsRevision = 0L

    fun launchApp(app: LaunchableApp): Boolean {
        if (!catalog.launch(app)) return false
        val next = statsStore.record(app.id)
        statsRevision++
        _state.update { it.copy(launchStats = it.launchStats + (app.id to next)) }
        return true
    }

    fun setOrbitFavorites(ids: List<String>) {
        val normalized = normalizeOrbitFavorites(ids)
        orbitStore.write(normalized)
        _state.update { it.copy(orbitFavorites = normalized) }
    }

    fun setPreferences(next: LauncherPreferences) {
        settingsStore.write(next)
        _state.update { it.copy(preferences = next) }
    }

    fun hide(app: LaunchableApp) {
        val current = _state.value.hiddenApps
        val next = hideApp(current, app.id)
        if (next != current) {
            hiddenStore.write(next)
            _state.update { it.copy(hiddenApps = next) }
        }
    }

    fun unhide(app: LaunchableApp) {
        val current = _state.value.hiddenApps
        val next = unhideApp(current, app.id)
        if (next != current) {
            hiddenStore.write(next)
            _state.update { it.copy(hiddenApps = next) }
        }
    }

    fun clearLaunchHistory() {
        statsStore.clear()
        statsRevision++
        _state.update { it.copy(launchStats = emptyMap()) }
    }

    fun refreshApps() {
        refreshJob?.cancel()
        _state.update { it.copy(loading = true, loadError = false) }
        val revisionAtStart = statsRevision
        refreshJob = viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    val refreshedApps = catalog.load()
                    Result.success(refreshedApps to statsStore.read(refreshedApps))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
            result.fold(
                onSuccess = { (refreshedApps, refreshedStats) ->
                    _state.update { current ->
                        current.copy(
                            apps = refreshedApps,
                            launchStats = statsAfterCatalogRefresh(
                                current.launchStats, refreshedStats, revisionAtStart, statsRevision
                            ),
                            loadError = false,
                            loading = false
                        )
                    }
                },
                onFailure = {
                    _state.update { it.copy(loadError = true, loading = false) }
                }
            )
        }
    }
}
