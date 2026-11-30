package dev.monolith.launcher

import android.content.Context
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LauncherPreferences
import dev.monolith.launcher.data.LaunchStatsStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LauncherViewModelTest {
    private val app = LaunchableApp("example.app/Example", "Example", "example.app", "Example")

    @Before
    fun resetTestPreferences() {
        val context = RuntimeEnvironment.getApplication()
        listOf("monolith_settings", "monolith_hidden_apps", "monolith_orbit", "monolith_launch_stats")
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
}
