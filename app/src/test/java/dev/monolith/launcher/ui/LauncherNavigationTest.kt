package dev.monolith.launcher.ui

import androidx.compose.runtime.saveable.SaverScope
import dev.monolith.launcher.data.LaunchableApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LauncherNavigationTest {
    private val app = LaunchableApp("example.app/Example", "Example", "example.app", "Example")

    @Test
    fun nestedSettingsReturnToDrawerAndKeepSearchUntilHome() {
        val nav = LauncherNavigation()
        nav.openDrawer()
        nav.updateQuery("Example")
        nav.openSettings(Screen.ALL_APPS)
        nav.openOrbitSettings()
        nav.back()
        assertEquals(Screen.SETTINGS, nav.screen)
        nav.openHiddenSettings()
        nav.finishSettingsPage()
        assertEquals(Screen.SETTINGS, nav.screen)
        nav.settingsBack()
        assertEquals(Screen.ALL_APPS, nav.screen)
        assertEquals("Example", nav.query)
        nav.back()
        assertEquals(Screen.HOME, nav.screen)
        assertEquals("", nav.query)
    }

    @Test
    fun settingsOpenedFromHomeReturnsHome() {
        val nav = LauncherNavigation()
        nav.openSettings(Screen.HOME)
        nav.openHiddenSettings()
        nav.back()
        nav.back()
        assertEquals(Screen.HOME, nav.screen)
    }

    @Test
    fun openingDrawerAndOrbitClearsOnlyTheirOwnQueries() {
        val nav = LauncherNavigation()
        nav.updateQuery("old")
        nav.openDrawer()
        assertEquals("", nav.query)
        nav.updateQuery("keep")
        nav.openSettings(Screen.ALL_APPS)
        nav.updateOrbitQuery("old orbit")
        nav.updatePinnedOnly(true)
        nav.openOrbitSettings()
        assertEquals("", nav.orbitQuery)
        assertEquals("keep", nav.query)
        assertTrue(nav.orbitPinnedOnly)
    }

    @Test
    fun homeRequestClosesAppActionsAndClearsDrawerQuery() {
        val nav = LauncherNavigation()
        nav.openDrawer()
        nav.updateQuery("Example")
        nav.showAppActions(app)
        nav.returnHome()
        assertEquals(Screen.HOME, nav.screen)
        assertEquals("", nav.query)
        assertNull(nav.selectedApp)
    }

    @Test
    fun homeRequestDismissesHistoryConfirmationWithoutClearingHistory() {
        val nav = LauncherNavigation()
        nav.openSettings(Screen.HOME)
        nav.showHistoryConfirmation()
        nav.returnHome()
        assertEquals(Screen.HOME, nav.screen)
        assertFalse(nav.confirmClearLaunchHistory)
        nav.returnHome()
        assertFalse(nav.confirmClearLaunchHistory)
    }

    @Test
    fun explicitSettingsHomeClearsDrawerQuery() {
        val nav = LauncherNavigation()
        nav.openDrawer()
        nav.updateQuery("Example")
        nav.openSettings(Screen.ALL_APPS)
        nav.settingsHome()
        assertEquals(Screen.HOME, nav.screen)
        assertEquals("", nav.query)
    }

    @Test
    fun savedNavigationRestoresFieldsButNotTransientAppActions() {
        val nav = LauncherNavigation()
        nav.openDrawer()
        nav.updateQuery("Example")
        nav.openSettings(Screen.ALL_APPS)
        nav.openOrbitSettings()
        nav.updateOrbitQuery("Orbit")
        nav.updatePinnedOnly(true)
        nav.showHistoryConfirmation()
        nav.showAppActions(app)

        val scope = object : SaverScope {
            override fun canBeSaved(value: Any): Boolean = true
        }
        val saved = with(LauncherNavigation.saver) { scope.save(nav) }
        val restored = requireNotNull(LauncherNavigation.saver.restore(requireNotNull(saved)))
        assertEquals(Screen.ORBIT_APPS, restored.screen)
        assertEquals(Screen.ALL_APPS, restored.settingsOrigin)
        assertEquals("Example", restored.query)
        assertEquals("Orbit", restored.orbitQuery)
        assertTrue(restored.orbitPinnedOnly)
        assertTrue(restored.confirmClearLaunchHistory)
        assertNull(restored.selectedApp)
        restored.dismissHistoryConfirmation()
        assertFalse(restored.confirmClearLaunchHistory)
    }
}
