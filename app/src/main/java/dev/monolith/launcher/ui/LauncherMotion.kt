package dev.monolith.launcher.ui

import dev.monolith.launcher.data.LauncherMotion

/** Existing normal timing is the reference; system reduced motion wins. */
internal fun launcherMotionDuration(mode: LauncherMotion, systemEnabled: Boolean): Int =
    if (!systemEnabled) 0 else when (mode) {
        LauncherMotion.NORMAL -> 420
        LauncherMotion.FAST -> 210
        LauncherMotion.OFF -> 0
    }

internal fun launcherMotionMillis(normalMillis: Int, duration: Int): Int =
    normalMillis * duration.coerceIn(0, 420) / 420

/** Twice the natural spring frequency for fast mode, retaining damping ratio. */
internal fun launcherMotionStiffness(duration: Int): Float =
    if (duration == 210) 720f else 180f
