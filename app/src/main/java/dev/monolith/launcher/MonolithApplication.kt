package dev.monolith.launcher

import android.app.Application
import dev.monolith.launcher.ui.AppIconCache
import dev.monolith.launcher.ui.ICON_CACHE_MIN_KIB
import dev.monolith.launcher.ui.iconCacheTrimBudget

/** Owns process-wide memory callbacks for the process-wide retained icon cache,
 * even when no Activity instance exists. No service or background task.
 */
@Suppress("DEPRECATION")
class MonolithApplication : Application() {
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        iconCacheTrimBudget(level)?.let(AppIconCache::shrinkBudget)
    }

    override fun onLowMemory() {
        super.onLowMemory()
        AppIconCache.shrinkBudget(ICON_CACHE_MIN_KIB)
    }
}
