package dev.monolith.launcher.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.monolith.launcher.R
import dev.monolith.launcher.data.DrawerProjectionRequest
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LaunchStats

/** Optional action menu, scoped to the current unfiltered published result. */
@Composable
internal fun DrawerNavigationMenu(
    apps: List<LaunchableApp>,
    request: DrawerProjectionRequest,
    launchStats: Map<String, LaunchStats>,
    onJump: (Int) -> Unit,
    onLaunch: (LaunchableApp) -> Unit
) {
    val letters = remember(apps, request.sort) { drawerLetterTargets(apps, request.sort) }
    val recent = remember(apps, launchStats) { lastVisibleDrawerApp(apps, launchStats) }
    var open by remember(request, apps) { mutableStateOf(false) }
    if (letters.isEmpty() && recent == null) return
    Box {
        TextButton(onClick = { open = true }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.drawer_navigate), fontSize = 12.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = Panel) {
            recent?.let { app ->
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.drawer_reopen_last, app.label)) },
                    onClick = { open = false; onLaunch(app) }
                )
            }
            letters.forEach { target ->
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.drawer_jump_letter, target.label)) },
                    onClick = { open = false; onJump(target.index) }
                )
            }
        }
    }
}
