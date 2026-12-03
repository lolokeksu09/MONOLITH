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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LaunchIntelligenceStoreTest {
    @Test fun optionalShortcutIdentityRoundTripsAndOldEventsRemainReadable() {
        val context = RuntimeEnvironment.getApplication()
        val history = context.getSharedPreferences("monolith_intelligence", Context.MODE_PRIVATE)
        val now = 1_800_000_000_000L
        history.edit().clear().putString("events",
            """[{"id":"pkg/Main","at":1799999999999,"slot":1}]""").commit()
        val store = LaunchIntelligenceStore(context)
        val old = LaunchEvent("pkg/Main", now - 1, 1)
        assertEquals(listOf(old), store.read(now))
        val action = LaunchEvent("pkg/Main", now, 1, "compose", endsSession = true)
        val search = LaunchEvent("pkg/Search", now, 1, fromSearch = true)
        store.write(listOf(old, action, search))
        assertEquals(listOf(old, action, search), LaunchIntelligenceStore(context).read(now))
        store.write(emptyList())
        assertFalse(history.contains("events"))
    }

    @Test fun optInAndBoundedHistoryPersistAndClearWithoutChangingLegacyCounters() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("monolith_settings", Context.MODE_PRIVATE)
        val history = context.getSharedPreferences("monolith_intelligence", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        history.edit().clear().commit()
        val settings = LauncherSettingsStore(context)
        assertFalse(settings.read().launchIntelligence)
        val before = settings.read()
        settings.write(before.copy(launchIntelligence = true))
        assertTrue(LauncherSettingsStore(context).read().launchIntelligence)
        val now = 1_800_000_000_000L
        val events = (0..150).map { LaunchEvent("app$it", now - 150 + it, 1) }
        val store = LaunchIntelligenceStore(context)
        store.write(events)
        assertEquals(events.takeLast(MAX_INTELLIGENCE_EVENTS), LaunchIntelligenceStore(context).read(now))
        store.write(emptyList())
        assertTrue(store.read(now).isEmpty())
        assertEquals(before.copy(launchIntelligence = true), settings.read())
        history.edit().putString("events", "broken json").commit()
        assertTrue(store.read(now).isEmpty())
        assertFalse(history.contains("events"))
    }
}
