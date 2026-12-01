package dev.monolith.launcher.ui

import android.content.ComponentCallbacks2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IconCacheBudgetTest {
    @Suppress("DEPRECATION")
    @Test fun trimLevelsShrinkWithoutConfusingVisibleAndBackgroundStates() {
        assertNull(iconCacheTrimBudget(0))
        assertEquals(ICON_CACHE_REDUCED_KIB, iconCacheTrimBudget(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN))
        assertEquals(ICON_CACHE_MIN_KIB, iconCacheTrimBudget(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND))
        assertEquals(ICON_CACHE_MIN_KIB, iconCacheTrimBudget(ComponentCallbacks2.TRIM_MEMORY_COMPLETE))
        assertEquals(ICON_CACHE_REDUCED_KIB, iconCacheTrimBudget(ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE))
        assertEquals(ICON_CACHE_MIN_KIB, iconCacheTrimBudget(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL))
    }

    @Test fun foregroundBudgetRespectsLowRamAndMemoryPressure() {
        assertEquals(8192, iconCacheForegroundBudget(false, false))
        assertEquals(4096, iconCacheForegroundBudget(true, false))
        assertEquals(2048, iconCacheForegroundBudget(false, true))
        assertEquals(2048, iconCacheForegroundBudget(true, true))
    }
}
