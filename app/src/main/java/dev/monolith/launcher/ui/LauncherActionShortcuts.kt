package dev.monolith.launcher.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import dev.monolith.launcher.data.AppTaskShortcut
import dev.monolith.launcher.data.LaunchEvent
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.ShortcutRecommendations
import dev.monolith.launcher.data.recommendAppShortcuts
import kotlinx.coroutines.awaitCancellation

/** Transient action-sheet work only. Navigation owns selection; ViewModel owns
 * history; Android repository owns the platform shortcut query and dispatch.
 */
@Composable
internal fun rememberAppActionShortcuts(
    app: LaunchableApp,
    available: Boolean,
    intelligenceEnabled: Boolean,
    intelligenceEvents: List<LaunchEvent>,
    loadAppShortcuts: suspend (LaunchableApp) -> List<AppTaskShortcut>
): ShortcutRecommendations {
    val owner = LocalLifecycleOwner.current
    val latestLoad by rememberUpdatedState(loadAppShortcuts)
    val packageRevision by remember(app.packageName) {
        derivedStateOf { AppIconCache.revisionFor(app.packageName) }
    }
    val shortcutState = remember(app, available, intelligenceEnabled, packageRevision) {
        mutableStateOf(emptyList<AppTaskShortcut>())
    }
    LaunchedEffect(owner, app, available, intelligenceEnabled, packageRevision) {
        if (available) owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            try {
                shortcutState.value = latestLoad(app)
                awaitCancellation()
            } finally {
                shortcutState.value = emptyList()
            }
        }
    }
    val shortcuts = shortcutState.value
    return remember(app, available, shortcuts, intelligenceEvents, intelligenceEnabled) {
        recommendAppShortcuts(app.id, if (available) shortcuts else emptyList(),
            if (intelligenceEnabled) intelligenceEvents else emptyList(),
            System.currentTimeMillis())
    }
}
