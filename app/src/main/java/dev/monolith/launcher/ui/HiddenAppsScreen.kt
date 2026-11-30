package dev.monolith.launcher.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.monolith.launcher.R
import dev.monolith.launcher.data.LaunchableApp

@Composable
internal fun HiddenAppsScreen(
    apps: List<LaunchableApp>,
    hiddenApps: Set<String>,
    onUnhideApp: (LaunchableApp) -> Unit,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(stringResource(R.string.hidden_apps_title),
            fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        Text(stringResource(R.string.hidden_apps_description),
            color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        val byId = remember(apps) { apps.associateBy { it.id } }
        val hiddenInstalled = remember(hiddenApps, byId) {
            hiddenApps.mapNotNull(byId::get).sortedBy { it.label }
        }
        if (hiddenInstalled.isEmpty()) {
            Text(stringResource(R.string.no_hidden_apps), color = Muted)
            Spacer(Modifier.weight(1f))
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(hiddenInstalled, key = { it.id }) { app ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(app.label, color = Foreground, modifier = Modifier.weight(1f),
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        TextButton(onClick = { onUnhideApp(app) }) {
                            Text(stringResource(R.string.unhide_app))
                        }
                    }
                }
            }
        }
        OutlinedButton(onClick = { onDone() }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.settings))
        }
}
}
