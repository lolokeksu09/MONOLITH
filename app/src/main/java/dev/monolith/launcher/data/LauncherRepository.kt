package dev.monolith.launcher.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class LauncherStoredSettings(
    val preferences: LauncherPreferences,
    val hiddenApps: Set<String>,
    val orbitFavorites: List<String>
)

internal data class LauncherCatalogSnapshot(
    val apps: List<LaunchableApp>,
    val launchStats: Map<String, LaunchStats>
)

/** Data boundary; callers own the refresh lifecycle and UI state. */
internal interface LauncherRepository {
    fun readSettings(): LauncherStoredSettings
    suspend fun loadCatalog(): LauncherCatalogSnapshot
    suspend fun loadChangedPackages(previous: List<LaunchableApp>, packages: Set<String>): LauncherCatalogSnapshot =
        loadCatalog()
    /** Null indicates a failed launch; failed launches must not record history. */
    fun launchApp(app: LaunchableApp): LaunchStats?
    suspend fun loadAppShortcuts(app: LaunchableApp): List<AppTaskShortcut> = emptyList()
    suspend fun loadShortcutCandidates(app: LaunchableApp): List<AppTaskShortcut> =
        loadAppShortcuts(app)
    fun launchShortcut(app: LaunchableApp, shortcutId: String): LaunchStats? = null
    fun writePreferences(value: LauncherPreferences)
    fun writeHiddenApps(ids: Set<String>)
    fun writeOrbitFavorites(ids: List<String>)
    fun clearLaunchHistory()
    fun readIntelligence(): List<LaunchEvent> = emptyList()
    fun writeIntelligence(events: List<LaunchEvent>) = Unit
}

/** Existing local storage adapter. No preference names or serialization formats change. */
internal class AndroidLauncherRepository(context: Context) : LauncherRepository {
    private val appContext = context.applicationContext
    private val catalog = AppCatalog(appContext)
    // Resolve the platform shortcut service only on the first action request.
    private val shortcuts by lazy { AppShortcutCatalog(appContext) }
    private val settings = LauncherSettingsStore(appContext)
    private val stats = LaunchStatsStore(appContext)
    private val intelligence = LaunchIntelligenceStore(appContext)
    private val hidden = HiddenAppsStore(appContext)
    private val orbit = OrbitFavoritesStore(appContext)

    override fun readSettings() = LauncherStoredSettings(
        preferences = settings.read(),
        hiddenApps = hidden.read(),
        orbitFavorites = orbit.read()
    )

    override suspend fun loadCatalog(): LauncherCatalogSnapshot = withContext(Dispatchers.IO) {
        val apps = catalog.load()
        LauncherCatalogSnapshot(apps, stats.read(apps))
    }

    override suspend fun loadChangedPackages(previous: List<LaunchableApp>, packages: Set<String>): LauncherCatalogSnapshot =
        withContext(Dispatchers.IO) {
            val apps = try {
                val changed = packages.flatMap { catalog.load(it) }
                mergePackageCatalog(previous, packages, changed)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                catalog.load()
            }
            LauncherCatalogSnapshot(apps, stats.read(apps))
        }

    override fun launchApp(app: LaunchableApp): LaunchStats? =
        if (catalog.launch(app)) stats.record(app.id) else null

    override suspend fun loadAppShortcuts(app: LaunchableApp): List<AppTaskShortcut> =
        withContext(Dispatchers.IO) { shortcuts.load(app) }

    override suspend fun loadShortcutCandidates(app: LaunchableApp): List<AppTaskShortcut> =
        withContext(Dispatchers.IO) { shortcuts.load(app, MAX_SHORTCUT_CANDIDATES) }

    override fun launchShortcut(app: LaunchableApp, shortcutId: String): LaunchStats? =
        if (shortcuts.launch(app, shortcutId)) stats.record(app.id) else null

    override fun writePreferences(value: LauncherPreferences) = settings.write(value)
    override fun writeHiddenApps(ids: Set<String>) = hidden.write(ids)
    override fun writeOrbitFavorites(ids: List<String>) = orbit.write(ids)
    override fun clearLaunchHistory() = stats.clear()
    override fun readIntelligence() = intelligence.read()
    override fun writeIntelligence(events: List<LaunchEvent>) = intelligence.write(events)
}
