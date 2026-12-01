package dev.monolith.launcher.ui

/** Work policy for the composition-owned drawer projection. */
internal enum class DrawerPreparation { IMMEDIATE, AFTER_FRAME, NONE }

internal fun drawerPreparation(screen: Screen): DrawerPreparation = when (screen) {
    Screen.HOME -> DrawerPreparation.AFTER_FRAME
    Screen.ALL_APPS -> DrawerPreparation.IMMEDIATE
    Screen.SETTINGS, Screen.ORBIT_APPS, Screen.HIDDEN_APPS -> DrawerPreparation.NONE
}
