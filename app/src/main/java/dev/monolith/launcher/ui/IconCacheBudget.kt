package dev.monolith.launcher.ui

import android.content.ComponentCallbacks2

internal const val ICON_CACHE_NORMAL_KIB = 8 * 1024
internal const val ICON_CACHE_REDUCED_KIB = 4 * 1024
internal const val ICON_CACHE_MIN_KIB = 2 * 1024

internal fun iconCacheForegroundBudget(lowRamDevice: Boolean, lowMemory: Boolean): Int =
    when {
        lowMemory -> ICON_CACHE_MIN_KIB
        lowRamDevice -> ICON_CACHE_REDUCED_KIB
        else -> ICON_CACHE_NORMAL_KIB
    }

/** Modern Android delivers UI_HIDDEN/BACKGROUND. Older devices can still
 * deliver running-pressure levels. Unknown lower levels are ignored.
 */
@Suppress("DEPRECATION")
internal fun iconCacheTrimBudget(level: Int): Int? = when {
    level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> ICON_CACHE_MIN_KIB
    level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> ICON_CACHE_REDUCED_KIB
    level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW -> ICON_CACHE_MIN_KIB
    level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE -> ICON_CACHE_REDUCED_KIB
    else -> null
}
