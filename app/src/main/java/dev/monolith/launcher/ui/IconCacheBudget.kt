package dev.monolith.launcher.ui

internal const val ICON_CACHE_NORMAL_KIB = 8 * 1024
internal const val ICON_CACHE_REDUCED_KIB = 4 * 1024
internal const val ICON_CACHE_MIN_KIB = 2 * 1024

internal fun iconCacheForegroundBudget(lowRamDevice: Boolean, lowMemory: Boolean): Int =
    when {
        lowMemory -> ICON_CACHE_MIN_KIB
        lowRamDevice -> ICON_CACHE_REDUCED_KIB
        else -> ICON_CACHE_NORMAL_KIB
    }
