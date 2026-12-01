package dev.monolith.launcher.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.monolith.launcher.R
import dev.monolith.launcher.data.AppTaskShortcut
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.ORBIT_CAPACITY
import dev.monolith.launcher.data.toggleOrbitFavorite

@Composable
internal fun ClearLaunchHistoryDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text(stringResource(R.string.history_clear_title)) },
        text = { Text(stringResource(R.string.history_clear_explanation)) },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onConfirm()
                }
            ) {
                Text(
                    stringResource(R.string.history_clear_confirm),
                    color = Color(0xFFE9A19A)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text(stringResource(R.string.cancel))
            }
        },
        containerColor = Panel,
        titleContentColor = Foreground,
        textContentColor = Muted
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LauncherAppActionsSheet(
    app: LaunchableApp,
    orbitFavorites: List<String>,
    onOrbitFavoritesChange: (List<String>) -> Unit,
    onLaunch: (LaunchableApp) -> Unit,
    onAppInfo: (LaunchableApp) -> Unit,
    onHideApp: (LaunchableApp) -> Unit,
    onDismiss: () -> Unit,
    shortcuts: List<AppTaskShortcut> = emptyList(),
    onLaunchShortcut: (AppTaskShortcut) -> Unit = {},
    recommendedShortcutIds: Set<String> = emptySet()
) {
    ModalBottomSheet(onDismissRequest = { onDismiss() }, containerColor = Panel) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 28.dp)) {
            Text(app.label, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text(app.packageName, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = { onLaunch(app) }) {
                Text(stringResource(R.string.open_app))
            }
            if (shortcuts.isNotEmpty()) {
                Text(stringResource(R.string.app_task_shortcuts), color = Muted, fontSize = 12.sp)
                shortcuts.forEach { shortcut ->
                    TextButton(onClick = { onLaunchShortcut(shortcut) }) {
                        Text(shortcut.label)
                    }
                    if (shortcut.id in recommendedShortcutIds) {
                        Text(stringResource(R.string.app_task_recommended), color = Muted,
                            fontSize = 11.sp, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
            val pinnedToOrbit = app.id in orbitFavorites
            TextButton(
                enabled = pinnedToOrbit || orbitFavorites.size < ORBIT_CAPACITY,
                onClick = {
                    onOrbitFavoritesChange(toggleOrbitFavorite(orbitFavorites, app.id))
                }
            ) {
                Text(
                    stringResource(
                        if (pinnedToOrbit) R.string.reference_unpin_orbit
                        else R.string.reference_pin_orbit
                    )
                )
            }
            Text(
                stringResource(
                    if (!pinnedToOrbit && orbitFavorites.size == ORBIT_CAPACITY)
                        R.string.reference_orbit_full
                    else R.string.reference_selected_count,
                    orbitFavorites.size, ORBIT_CAPACITY
                ),
                modifier = Modifier.padding(start = 12.dp),
                color = Muted, fontSize = 11.sp
            )
            TextButton(onClick = { onDismiss(); onAppInfo(app) }) {
                Text(stringResource(R.string.app_info))
            }
            TextButton(onClick = { onDismiss(); onHideApp(app) }) {
                Text(stringResource(R.string.hide_app))
            }
        }
    }
}
