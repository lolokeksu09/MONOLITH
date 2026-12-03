package dev.monolith.launcher

import android.content.Context
import android.os.Looper
import dev.monolith.launcher.data.LaunchStats
import dev.monolith.launcher.data.LaunchEvent
import dev.monolith.launcher.data.LauncherCatalogSnapshot
import dev.monolith.launcher.data.LauncherRepository
import dev.monolith.launcher.data.LauncherStoredSettings
import kotlinx.coroutines.CompletableDeferred
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LauncherPreferences
import dev.monolith.launcher.data.LaunchStatsStore
import dev.monolith.launcher.data.LaunchIntelligenceStore
import dev.monolith.launcher.data.AppIconStyle
import dev.monolith.launcher.data.AppSort
import dev.monolith.launcher.data.DrawerSearchPosition
import dev.monolith.launcher.data.LauncherMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.LooperMode
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@LooperMode(LooperMode.Mode.PAUSED)
class LauncherViewModelTest {
    private val app = LaunchableApp("example.app/Example", "Example", "example.app", "Example")

    @Before
    fun resetTestPreferences() {
        val context = RuntimeEnvironment.getApplication()
        listOf("monolith_settings", "monolith_hidden_apps", "monolith_orbit", "monolith_launch_stats", "monolith_intelligence")
            .forEach { context.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit() }
    }

    @Test
    fun preferencesHiddenAppsAndFavoritesSurviveNewStateOwner() {
        val application = RuntimeEnvironment.getApplication()
        val model = LauncherViewModel(application)
        val preferences = LauncherPreferences(drawerColumns = 5, showDrawerSearch = false)
        model.setPreferences(preferences)
        model.hide(app)
        model.setOrbitFavorites(listOf(app.id, app.id))
        assertEquals(preferences, model.state.value.preferences)
        assertEquals(setOf(app.id), model.state.value.hiddenApps)
        assertEquals(listOf(app.id), model.state.value.orbitFavorites)

        val recreated = LauncherViewModel(application)
        assertEquals(preferences, recreated.state.value.preferences)
        assertEquals(setOf(app.id), recreated.state.value.hiddenApps)
        assertEquals(listOf(app.id), recreated.state.value.orbitFavorites)
        recreated.unhide(app)
        assertTrue(recreated.state.value.hiddenApps.isEmpty())
        assertTrue(LauncherViewModel(application).state.value.hiddenApps.isEmpty())
    }

    @Test
    fun combinedBetaPreferencesAndLearnedActionsSurviveRecreationAndClearIndependently() {
        val application = RuntimeEnvironment.getApplication()
        val model = LauncherViewModel(application)
        val hidden = LaunchableApp("other.app/Main", "Other", "other.app", "Main")
        val preferences = LauncherPreferences(
            drawerColumns = 6, showDrawerSearch = true,
            drawerSearchPosition = DrawerSearchPosition.BOTTOM, appSort = AppSort.Z_A,
            appIconStyle = AppIconStyle.INK, orbitDensity = 8,
            smartDrawerSearch = true, adaptiveOrbit = true,
            homeSwipeGestures = false, drawerSwipeDismiss = false,
            orbitHaptics = true, drawerAutoFocus = true,
            motion = LauncherMotion.FAST, launchIntelligence = true,
            drawerQuickNavigation = true
        )
        model.setPreferences(preferences)
        model.setOrbitFavorites(listOf(app.id))
        model.hide(hidden)
        val events = listOf(LaunchEvent(app.id, System.currentTimeMillis() - 1, 1, "compose"))
        LaunchIntelligenceStore(application).write(events)
        LaunchStatsStore(application).record(app.id, 100L)

        val recreated = LauncherViewModel(application)
        assertEquals(preferences, recreated.state.value.preferences)
        assertEquals(listOf(app.id), recreated.state.value.orbitFavorites)
        assertEquals(setOf(hidden.id), recreated.state.value.hiddenApps)
        assertEquals(events, recreated.state.value.intelligenceEvents)
        recreated.setPreferences(preferences.copy(launchIntelligence = false))
        assertTrue(LaunchIntelligenceStore(application).read().isEmpty())
        assertEquals(1L, LaunchStatsStore(application).read(listOf(app)).getValue(app.id).count)
        val disabled = LauncherViewModel(application)
        assertEquals(preferences.copy(launchIntelligence = false), disabled.state.value.preferences)
        assertTrue(disabled.state.value.intelligenceEvents.isEmpty())
        assertEquals(listOf(app.id), disabled.state.value.orbitFavorites)
        assertEquals(setOf(hidden.id), disabled.state.value.hiddenApps)
        disabled.clearLaunchHistory()
        assertEquals(0L, LaunchStatsStore(application).read(listOf(app)).getValue(app.id).count)
        assertEquals(preferences.copy(launchIntelligence = false), disabled.state.value.preferences)
        assertEquals(listOf(app.id), disabled.state.value.orbitFavorites)
        assertEquals(setOf(hidden.id), disabled.state.value.hiddenApps)
    }

    @Test
    fun clearingHistoryDoesNotClearFavoritesOrPreferences() {
        val application = RuntimeEnvironment.getApplication()
        val stats = LaunchStatsStore(application)
        stats.record(app.id, 100L)
        val model = LauncherViewModel(application)
        val preferences = LauncherPreferences(drawerColumns = 6)
        model.setPreferences(preferences)
        model.setOrbitFavorites(listOf(app.id))
        model.hide(app)
        model.clearLaunchHistory()
        assertTrue(model.state.value.launchStats.isEmpty())
        assertEquals(0L, stats.read(listOf(app)).getValue(app.id).count)
        assertEquals(preferences, model.state.value.preferences)
        assertEquals(listOf(app.id), model.state.value.orbitFavorites)
        assertEquals(setOf(app.id), model.state.value.hiddenApps)
    }

    @Test
    fun failedLaunchDoesNotChangeHistoryAndSuccessfulLaunchRecordsOnce() {
        val repository = FakeLauncherRepository()
        val model = LauncherViewModel(RuntimeEnvironment.getApplication(), repository)
        repository.allowLaunch = false
        assertFalse(model.launchApp(app))
        assertTrue(model.state.value.launchStats.isEmpty())
        assertEquals(0, repository.recordedLaunches)

        repository.allowLaunch = true
        assertTrue(model.launchApp(app))
        assertEquals(1, repository.recordedLaunches)
        assertEquals(LaunchStats(1L, 100L), model.state.value.launchStats[app.id])
    }

    @Test
    fun intelligenceCollectsOnlySuccessfulOptInLaunchesAndClearsIndependently() {
        val repository = FakeLauncherRepository()
        val model = LauncherViewModel(RuntimeEnvironment.getApplication(), repository)
        assertTrue(model.launchApp(app))
        assertTrue(model.state.value.intelligenceEvents.isEmpty())
        model.setPreferences(LauncherPreferences(launchIntelligence = true))
        repository.allowLaunch = false
        assertFalse(model.launchApp(app))
        assertTrue(model.state.value.intelligenceEvents.isEmpty())
        repository.allowLaunch = true
        assertTrue(model.launchApp(app))
        assertEquals(listOf(app.id), model.state.value.intelligenceEvents.map { it.appId })
        assertEquals(model.state.value.intelligenceEvents, repository.learned)
        model.hide(app)
        assertTrue(model.launchApp(app))
        assertEquals(1, model.state.value.intelligenceEvents.size)
        model.setPreferences(LauncherPreferences())
        assertTrue(repository.learned.isEmpty())
        assertTrue(model.state.value.intelligenceEvents.isEmpty())
        assertEquals(3L, model.state.value.launchStats.getValue(app.id).count)
        model.unhide(app)
        model.setPreferences(LauncherPreferences(launchIntelligence = true))
        assertTrue(model.launchApp(app))
        model.clearLaunchHistory()
        assertTrue(repository.learned.isEmpty())
        assertTrue(model.state.value.intelligenceEvents.isEmpty())
        assertTrue(model.state.value.launchStats.isEmpty())
    }

    @Test
    fun searchProvenanceRequiresSuccessfulOptInSmartSearchAndVisibleApp() {
        val repository = FakeLauncherRepository()
        val model = LauncherViewModel(RuntimeEnvironment.getApplication(), repository)
        val enabled = LauncherPreferences(launchIntelligence = true, smartDrawerSearch = true)
        assertTrue(model.launchApp(app, fromSearch = true))
        assertTrue(repository.learned.isEmpty())
        model.setPreferences(enabled)
        repository.allowLaunch = false
        assertFalse(model.launchApp(app, fromSearch = true))
        assertTrue(repository.learned.isEmpty())
        repository.allowLaunch = true
        assertTrue(model.launchApp(app))
        assertTrue(model.launchApp(app, fromSearch = true))
        assertTrue(model.launchShortcut(app, "compose"))
        model.setPreferences(enabled.copy(smartDrawerSearch = false))
        assertTrue(model.launchApp(app, fromSearch = true))
        model.setPreferences(enabled.copy(showDrawerSearch = false))
        assertTrue(model.launchApp(app, fromSearch = true))
        model.setPreferences(enabled)
        model.hide(app)
        assertTrue(model.launchApp(app, fromSearch = true))
        assertEquals(listOf(false, true, false, false, false),
            repository.learned.map { it.fromSearch })
        assertTrue(repository.learned.last().endsSession)
        model.setPreferences(LauncherPreferences())
        assertTrue(repository.learned.isEmpty())
        model.unhide(app)
        model.setPreferences(enabled)
        assertTrue(model.launchApp(app, fromSearch = true))
        model.clearLaunchHistory()
        assertTrue(repository.learned.isEmpty())
    }

    @Test
    fun intelligenceLearnsOnlySuccessfulShortcutActionsAndClearsWithHistory() {
        val repository = FakeLauncherRepository()
        val model = LauncherViewModel(RuntimeEnvironment.getApplication(), repository)
        model.setPreferences(LauncherPreferences(launchIntelligence = true))
        repository.allowLaunch = false
        assertFalse(model.launchShortcut(app, "compose"))
        assertTrue(model.state.value.intelligenceEvents.isEmpty())
        repository.allowLaunch = true
        assertTrue(model.launchShortcut(app, "compose"))
        assertTrue(model.launchApp(app))
        assertEquals(listOf("compose", null), model.state.value.intelligenceEvents.map { it.shortcutId })
        assertEquals(model.state.value.intelligenceEvents, repository.learned)
        model.hide(app)
        assertTrue(model.launchShortcut(app, "other"))
        assertEquals(2, repository.learned.size)
        assertTrue(repository.learned.last().endsSession)
        assertEquals(listOf("compose", null), repository.learned.map { it.shortcutId })
        model.setPreferences(LauncherPreferences())
        assertTrue(repository.learned.isEmpty())
        assertTrue(model.state.value.intelligenceEvents.isEmpty())
        assertEquals(3L, model.state.value.launchStats.getValue(app.id).count)
        model.unhide(app)
        model.setPreferences(LauncherPreferences(launchIntelligence = true))
        assertTrue(model.launchShortcut(app, "compose"))
        model.clearLaunchHistory()
        assertTrue(repository.learned.isEmpty())
        assertTrue(model.state.value.intelligenceEvents.isEmpty())
    }

    @Test
    fun refreshFailureRetainsLastCatalogAndRetryRecovers() {
        val repository = FakeLauncherRepository()
        val model = LauncherViewModel(RuntimeEnvironment.getApplication(), repository)
        model.refreshApps()
        repository.pending.complete(LauncherCatalogSnapshot(listOf(app), emptyMap()))
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(listOf(app), model.state.value.apps)
        assertFalse(model.state.value.loading)

        repository.pending = CompletableDeferred()
        model.refreshApps()
        repository.pending.completeExceptionally(IllegalStateException("catalog unavailable"))
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(listOf(app), model.state.value.apps)
        assertTrue(model.state.value.loadError)
        assertFalse(model.state.value.loading)

        repository.pending = CompletableDeferred()
        model.refreshApps()
        repository.pending.complete(LauncherCatalogSnapshot(emptyList(), emptyMap()))
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(model.state.value.apps.isEmpty())
        assertFalse(model.state.value.loadError)
        assertFalse(model.state.value.loading)
    }

    @Test
    fun pendingRefreshCannotRestoreClearedHistory() {
        val repository = FakeLauncherRepository()
        val model = LauncherViewModel(RuntimeEnvironment.getApplication(), repository)
        assertTrue(model.launchApp(app))
        model.refreshApps()
        shadowOf(Looper.getMainLooper()).idle()
        model.clearLaunchHistory()
        repository.pending.complete(
            LauncherCatalogSnapshot(listOf(app), mapOf(app.id to LaunchStats(1L, 100L)))
        )
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(listOf(app), model.state.value.apps)
        assertTrue(model.state.value.launchStats.isEmpty())
        assertFalse(model.state.value.loading)
    }

    @Test
    fun cancelledRefreshCannotReplaceNewerCatalog() {
        val repository = FakeLauncherRepository()
        val model = LauncherViewModel(RuntimeEnvironment.getApplication(), repository)
        val old = repository.pending
        model.refreshApps()
        shadowOf(Looper.getMainLooper()).idle()

        repository.pending = CompletableDeferred()
        model.refreshApps()
        repository.pending.complete(LauncherCatalogSnapshot(listOf(app), emptyMap()))
        shadowOf(Looper.getMainLooper()).idle()
        old.complete(LauncherCatalogSnapshot(emptyList(), emptyMap()))
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(listOf(app), model.state.value.apps)
        assertFalse(model.state.value.loading)
        assertFalse(model.state.value.loadError)
    }

    @Test
    fun pauseOnlyResumeReusesInFlightAndReadyCatalogButStopForcesRecovery() {
        val repository = FakeLauncherRepository()
        val model = LauncherViewModel(RuntimeEnvironment.getApplication(), repository)
        model.refreshForResume(true)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(1, repository.fullQueries)
        model.refreshForResume(false)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(1, repository.fullQueries)
        repository.pending.complete(LauncherCatalogSnapshot(listOf(app), emptyMap()))
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(listOf(app), model.state.value.apps)
        model.refreshForResume(false)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(1, repository.fullQueries)
        repository.pending = CompletableDeferred()
        model.refreshForResume(true)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(2, repository.fullQueries)
        repository.pending.complete(LauncherCatalogSnapshot(emptyList(), emptyMap()))
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(model.state.value.apps.isEmpty())
        assertFalse(model.state.value.loading)
        model.refreshForResume(false)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(2, repository.fullQueries)
    }

    @Test
    fun pauseOnlyResumeRetriesFailedCatalogAndExplicitRetryRemainsAuthoritative() {
        val repository = FakeLauncherRepository()
        val model = LauncherViewModel(RuntimeEnvironment.getApplication(), repository)
        model.refreshForResume(true)
        repository.pending.completeExceptionally(IllegalStateException("catalog unavailable"))
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(model.state.value.loadError)
        repository.pending = CompletableDeferred()
        model.refreshForResume(false)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(2, repository.fullQueries)
        repository.pending.complete(LauncherCatalogSnapshot(listOf(app), emptyMap()))
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(model.state.value.loadError)
        repository.pending = CompletableDeferred()
        model.refreshApps()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(3, repository.fullQueries)
        repository.pending.complete(LauncherCatalogSnapshot(listOf(app), emptyMap()))
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(model.state.value.loading)
    }

    @Test
    fun packageRefreshUsesScopedQueryOnlyAfterSuccessfulFullScan() {
        val repository = FakeLauncherRepository()
        val model = LauncherViewModel(RuntimeEnvironment.getApplication(), repository)
        model.refreshChangedPackages(setOf("first"))
        repository.pending.complete(LauncherCatalogSnapshot(listOf(app), emptyMap()))
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(repository.scopedQueries.isEmpty())
        repository.pending = CompletableDeferred()
        model.refreshChangedPackages(setOf("second"))
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(listOf(setOf("second")), repository.scopedQueries)
        repository.pending = CompletableDeferred()
        model.refreshChangedPackages(setOf("third"))
        shadowOf(Looper.getMainLooper()).idle()
        // The second scan was cancelled: a full scan must recover both changes.
        assertEquals(listOf(setOf("second")), repository.scopedQueries)
        repository.pending.complete(LauncherCatalogSnapshot(emptyList(), emptyMap()))
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(model.state.value.apps.isEmpty())
        assertFalse(model.state.value.loadError)
    }

    private class FakeLauncherRepository : LauncherRepository {
        var pending = CompletableDeferred<LauncherCatalogSnapshot>()
        var allowLaunch = true
        var recordedLaunches = 0
        var learned: List<LaunchEvent> = emptyList()
        override fun readIntelligence() = learned
        override fun writeIntelligence(events: List<LaunchEvent>) { learned = events.toList() }
        val scopedQueries = mutableListOf<Set<String>>()
        var fullQueries = 0

        override fun readSettings() =
            LauncherStoredSettings(LauncherPreferences(), emptySet(), emptyList())

        override suspend fun loadCatalog(): LauncherCatalogSnapshot {
            fullQueries++
            return pending.await()
        }
        override suspend fun loadChangedPackages(previous: List<LaunchableApp>, packages: Set<String>): LauncherCatalogSnapshot {
            scopedQueries += packages
            return pending.await()
        }

        override fun launchApp(app: LaunchableApp): LaunchStats? {
            if (!allowLaunch) return null
            recordedLaunches++
            return LaunchStats(recordedLaunches.toLong(), 100L)
        }

        override fun launchShortcut(app: LaunchableApp, shortcutId: String): LaunchStats? =
            launchApp(app)

        override fun writePreferences(value: LauncherPreferences) = Unit
        override fun writeHiddenApps(ids: Set<String>) = Unit
        override fun writeOrbitFavorites(ids: List<String>) = Unit
        override fun clearLaunchHistory() { recordedLaunches = 0 }
    }
}
