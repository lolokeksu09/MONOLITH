package dev.monolith.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class IconCacheBudgetTest {
    @Test fun foregroundBudgetRespectsLowRamAndMemoryPressure() {
        assertEquals(8192, iconCacheForegroundBudget(false, false))
        assertEquals(4096, iconCacheForegroundBudget(true, false))
        assertEquals(2048, iconCacheForegroundBudget(false, true))
        assertEquals(2048, iconCacheForegroundBudget(true, true))
    }
}
