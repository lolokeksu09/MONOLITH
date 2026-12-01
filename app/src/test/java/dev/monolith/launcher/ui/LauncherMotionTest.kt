package dev.monolith.launcher.ui

import dev.monolith.launcher.data.LauncherMotion
import org.junit.Assert.assertEquals
import org.junit.Test

class LauncherMotionTest {
    @Test fun normalAndFastPreserveExpectedTimingRatios() {
        assertEquals(420, launcherMotionDuration(LauncherMotion.NORMAL, true))
        assertEquals(210, launcherMotionDuration(LauncherMotion.FAST, true))
        assertEquals(0, launcherMotionDuration(LauncherMotion.OFF, true))
        assertEquals(180, launcherMotionMillis(180, 420))
        assertEquals(90, launcherMotionMillis(180, 210))
        assertEquals(0, launcherMotionMillis(180, 0))
        assertEquals(180f, launcherMotionStiffness(420), 0f)
        assertEquals(720f, launcherMotionStiffness(210), 0f)
    }

    @Test fun systemReducedMotionOverridesEveryLocalChoice() {
        LauncherMotion.entries.forEach {
            assertEquals(0, launcherMotionDuration(it, false))
        }
    }
}
