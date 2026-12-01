package dev.monolith.launcher.data

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Real SharedPreferences read/write, not just enum parsing. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DrawerSearchPositionStoreTest {
    @Test
    fun optInBottomSurvivesReinstantiationWithoutChangingOtherSettings() {
        val context = RuntimeEnvironment.getApplication()
        val raw = context.getSharedPreferences("monolith_settings", Context.MODE_PRIVATE)
        raw.edit().clear().commit()

        val store = LauncherSettingsStore(context)
        assertEquals(DrawerSearchPosition.TOP, store.read().drawerSearchPosition)

        store.write(LauncherPreferences(
            drawerColumns = 6,
            showDrawerSearch = true,
            appSort = AppSort.FREQUENT,
            appIconStyle = AppIconStyle.MONO,
            orbitDensity = 8,
            drawerSearchPosition = DrawerSearchPosition.BOTTOM
        ))
        val restored = LauncherSettingsStore(context).read()
        assertEquals(DrawerSearchPosition.BOTTOM, restored.drawerSearchPosition)
        assertEquals(6, restored.drawerColumns)
        assertTrue(restored.showDrawerSearch)
        assertEquals(AppSort.FREQUENT, restored.appSort)
        assertEquals(AppIconStyle.MONO, restored.appIconStyle)
        assertEquals(8, restored.orbitDensity)

        raw.edit().putString("drawer_search_position", "unknown-value").commit()
        assertEquals(DrawerSearchPosition.TOP, LauncherSettingsStore(context).read().drawerSearchPosition)
    }

    @Test
    fun smartSearchAndAdaptiveOrbitAreOptInAndPersistWithoutResettingExistingSettings() {
        val context = RuntimeEnvironment.getApplication()
        val raw = context.getSharedPreferences("monolith_settings", Context.MODE_PRIVATE)
        raw.edit().clear().putInt("drawer_columns", 5).putString("app_sort", "Z_A").commit()
        val store = LauncherSettingsStore(context)
        val before = store.read()
        assertFalse(before.smartDrawerSearch)
        assertFalse(before.adaptiveOrbit)
        store.write(before.copy(smartDrawerSearch = true, adaptiveOrbit = true))
        val after = LauncherSettingsStore(context).read()
        assertTrue(after.smartDrawerSearch)
        assertTrue(after.adaptiveOrbit)
        assertEquals(before, after.copy(smartDrawerSearch = false, adaptiveOrbit = false))
    }

    @Test
    fun interactionPreferencesKeepLegacyDefaultsAndPersistAllChoices() {
        val context = RuntimeEnvironment.getApplication()
        val raw = context.getSharedPreferences("monolith_settings", Context.MODE_PRIVATE)
        raw.edit().clear().putInt("drawer_columns", 5).putString("app_icon_style", "INK").commit()
        val store = LauncherSettingsStore(context)
        val before = store.read()
        assertTrue(before.homeSwipeGestures)
        assertTrue(before.drawerSwipeDismiss)
        assertFalse(before.orbitHaptics)
        assertFalse(before.drawerAutoFocus)
        assertEquals(LauncherMotion.NORMAL, before.motion)
        assertFalse(before.drawerQuickNavigation)
        val changed = before.copy(homeSwipeGestures = false, drawerSwipeDismiss = false,
            orbitHaptics = true, drawerAutoFocus = true, motion = LauncherMotion.FAST,
            drawerQuickNavigation = true)
        store.write(changed)
        assertEquals(changed, LauncherSettingsStore(context).read())
        raw.edit().putString("launcher_motion", "unknown").commit()
        assertEquals(changed.copy(motion = LauncherMotion.NORMAL), store.read())
    }

    @Test
    fun disabledDrawerSearchRemainsDisabledWithBottomPositionSaved() {
        val context = RuntimeEnvironment.getApplication()
        val raw = context.getSharedPreferences("monolith_settings", Context.MODE_PRIVATE)
        raw.edit().clear().commit()
        LauncherSettingsStore(context).write(LauncherPreferences(
            showDrawerSearch = false,
            drawerSearchPosition = DrawerSearchPosition.BOTTOM
        ))
        val stored = LauncherSettingsStore(context).read()
        assertFalse(stored.showDrawerSearch)
        assertEquals(DrawerSearchPosition.BOTTOM, stored.drawerSearchPosition)
        assertEquals("", effectiveDrawerQuery("stale", stored.showDrawerSearch))
    }
}
