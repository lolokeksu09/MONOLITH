package dev.monolith.launcher

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.monolith.launcher.data.LaunchStats
import dev.monolith.launcher.data.LaunchEvent
import dev.monolith.launcher.data.retainLaunchEvents
import dev.monolith.launcher.data.appendLaunchEvent
import dev.monolith.launcher.data.breakLaunchSession
import dev.monolith.launcher.data.AndroidLauncherRepository
import dev.monolith.launcher.data.LauncherRepository
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LauncherPreferences
import dev.monolith.launcher.data.hideApp
import dev.monolith.launcher.data.normalizeOrbitFavorites
import dev.monolith.launcher.data.unhideApp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
    val loadError: Boolean = false,
    val intelligenceEvents: List<LaunchEvent> = emptyList()
)

/** Owns launcher data and refresh jobs; HOME role, intents and UI effects stay in Activity. */
internal class LauncherViewModel(
    application: Application,
    private val repository: LauncherRepository
) : AndroidViewModel(application) {
    constructor(application: Application) : this(application, AndroidLauncherRepository(application))

    private val _state = MutableStateFlow(
        repository.readSettings().let { stored ->
            LauncherUiState(
                preferences = stored.preferences,
                hiddenApps = stored.hiddenApps,
                orbitFavorites = stored.orbitFavorites,
                intelligenceEvents = if (stored.preferences.launchIntelligence)
                    repository.readIntelligence() else emptyList()
            )
        }
    )
    val state: StateFlow<LauncherUiState> = _state.asStateFlow()

    init {
        // Recover an interrupted disable and never restore old opt-in history.
        if (!_state.value.preferences.launchIntelligence) repository.writeIntelligence(emptyList())
    }

    private var refreshJob: Job? = null
    // State mutations and revision increments are confined to the main thread.
    private var statsRevision = 0L

    fun launchApp(app: LaunchableApp, fromSearch: Boolean = false): Boolean {
        val next = repository.launchApp(app) ?: return false
        recordSuccessfulLaunch(app, next, fromSearch = fromSearch)
        return true
    }

    suspend fun loadAppShortcuts(app: LaunchableApp) =
        if (_state.value.preferences.launchIntelligence) repository.loadShortcutCandidates(app)
        else repository.loadAppShortcuts(app)

    fun launchShortcut(app: LaunchableApp, shortcutId: String): Boolean {
        val next = repository.launchShortcut(app, shortcutId) ?: return false
        recordSuccessfulLaunch(app, next, shortcutId)
        return true
    }

    private fun recordSuccessfulLaunch(app: LaunchableApp, next: LaunchStats,
        shortcutId: String? = null, fromSearch: Boolean = false) {
        statsRevision++
        val current = _state.value
        val events = if (current.preferences.launchIntelligence) {
            val now = System.currentTimeMillis()
            val nextEvents = if (app.id in current.hiddenApps)
                breakLaunchSession(current.intelligenceEvents, now)
            else appendLaunchEvent(current.intelligenceEvents, app.id, now, shortcutId = shortcutId,
                fromSearch = fromSearch && current.preferences.showDrawerSearch &&
                    current.preferences.smartDrawerSearch)
            if (nextEvents != current.intelligenceEvents) repository.writeIntelligence(nextEvents)
            nextEvents
        } else current.intelligenceEvents
        _state.update { it.copy(launchStats = it.launchStats + (app.id to next),
            intelligenceEvents = events) }
    }

    fun setOrbitFavorites(ids: List<String>) {
        val normalized = normalizeOrbitFavorites(ids)
        repository.writeOrbitFavorites(normalized)
        _state.update { it.copy(orbitFavorites = normalized) }
    }

    fun setPreferences(next: LauncherPreferences) {
        val current = _state.value
        val events = if (!next.launchIntelligence || !current.preferences.launchIntelligence) {
            if (current.preferences.launchIntelligence != next.launchIntelligence)
                repository.writeIntelligence(emptyList())
            emptyList()
        } else current.intelligenceEvents
        repository.writePreferences(next)
        _state.update { it.copy(preferences = next, intelligenceEvents = events) }
    }

    fun hide(app: LaunchableApp) {
        val current = _state.value.hiddenApps
        val next = hideApp(current, app.id)
        if (next != current) {
            repository.writeHiddenApps(next)
            _state.update { it.copy(hiddenApps = next) }
        }
    }

    fun unhide(app: LaunchableApp) {
        val current = _state.value.hiddenApps
        val next = unhideApp(current, app.id)
        if (next != current) {
            repository.writeHiddenApps(next)
            _state.update { it.copy(hiddenApps = next) }
        }
    }

    fun clearLaunchHistory() {
        repository.clearLaunchHistory()
        repository.writeIntelligence(emptyList())
        statsRevision++
        _state.update { it.copy(launchStats = emptyMap(), intelligenceEvents = emptyList()) }
    }

    fun refreshApps() {
        pruneIntelligenceHistory()
        refreshCatalog(null)
    }

    /** Reuse a ready catalog or an active scan on pause-only resumes.
     * Recovery after STOPPED, explicit retry, and package updates retain
     * their existing authoritative refresh behavior.
     */
    fun refreshForResume(recoveryRequired: Boolean) {
        pruneIntelligenceHistory()
        val current = _state.value
        if (recoveryRequired ||
            (refreshJob?.isActive != true && (current.loading || current.loadError))) {
            refreshCatalog(null)
        }
    }

    private fun pruneIntelligenceHistory() {
        val current = _state.value
        if (current.preferences.launchIntelligence) {
            val retained = retainLaunchEvents(current.intelligenceEvents, System.currentTimeMillis())
            if (retained != current.intelligenceEvents) {
                repository.writeIntelligence(retained)
                _state.update { it.copy(intelligenceEvents = retained) }
            }
        }
    }

    fun refreshChangedPackages(packages: Set<String>?) {
        val current = _state.value
        // If a scan is already pending, or the previous scan failed, a full
        // scan is required: otherwise cancelling could lose an earlier change.
        val scoped = packages?.takeIf {
            it.isNotEmpty() && !current.loading && !current.loadError && refreshJob?.isActive != true
        }
        refreshCatalog(scoped)
    }

    private fun refreshCatalog(packages: Set<String>?) {
        val previous = _state.value.apps
        refreshJob?.cancel()
        _state.update { it.copy(loading = true, loadError = false) }
        val revisionAtStart = statsRevision
        refreshJob = viewModelScope.launch {
            val result = try {
                Result.success(if (packages == null) repository.loadCatalog()
                    else repository.loadChangedPackages(previous, packages))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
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
