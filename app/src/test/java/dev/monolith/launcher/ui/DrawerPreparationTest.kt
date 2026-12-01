package dev.monolith.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class DrawerPreparationTest {
    @Test fun onlyHomeSpeculatesAndAnOpenedDrawerNeverWaitsForWarmup() {
        assertEquals(DrawerPreparation.AFTER_FRAME, drawerPreparation(Screen.HOME))
        assertEquals(DrawerPreparation.IMMEDIATE, drawerPreparation(Screen.ALL_APPS))
        assertEquals(DrawerPreparation.NONE, drawerPreparation(Screen.SETTINGS))
        assertEquals(DrawerPreparation.NONE, drawerPreparation(Screen.ORBIT_APPS))
        assertEquals(DrawerPreparation.NONE, drawerPreparation(Screen.HIDDEN_APPS))
    }
}
