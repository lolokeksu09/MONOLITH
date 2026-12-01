package dev.monolith.launcher.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import dev.monolith.launcher.data.AppIconStyle
import dev.monolith.launcher.data.LaunchableApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** Warm at most six visible drawer items, prioritizing up to three learned predictions.
 * HOME callers own cancellation;
 * the cache coalesces misses with on-demand renders. No background service.
 */
@Composable
internal fun WarmDrawerIcons(
    apps: List<LaunchableApp>, style: AppIconStyle,
    intelligenceScores: Map<String, Int> = emptyMap()
) {
    val context = LocalContext.current.applicationContext
    val owner = LocalLifecycleOwner.current
    val sizePx = (48 * LocalDensity.current.density).roundToInt().coerceIn(48, 256)
    val candidates = androidx.compose.runtime.remember(apps, intelligenceScores) {
        drawerWarmupCandidates(apps, intelligenceScores)
    }
    LaunchedEffect(owner, candidates, style, sizePx) {
        if (candidates.isEmpty()) return@LaunchedEffect
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            delay(350)
            if (AppIconCache.budgetKiB() < ICON_CACHE_NORMAL_KIB) return@repeatOnLifecycle
            withContext(Dispatchers.IO) {
                for (app in candidates) {
                    ensureActive()
                    if (AppIconCache.budgetKiB() < ICON_CACHE_NORMAL_KIB) break
                    AppIconCache.load(context, app, style, sizePx)
                }
            }
        }
    }
}
