package dev.monolith.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.monolith.launcher.R
import dev.monolith.launcher.data.AppIconStyle
import dev.monolith.launcher.data.DrawerSearchPosition
import dev.monolith.launcher.data.DrawerProjectionRequest
import dev.monolith.launcher.data.DrawerProjectionResult
import dev.monolith.launcher.data.projectDrawerApps
import dev.monolith.launcher.data.matchingDrawerApps
import dev.monolith.launcher.data.AppSort
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LaunchStats
import dev.monolith.launcher.data.LauncherPreferences
import dev.monolith.launcher.data.chooseReferenceApps
import dev.monolith.launcher.data.chooseRecentlyOpenedApps
import dev.monolith.launcher.data.filterApps
import dev.monolith.launcher.data.filterHiddenApps
import dev.monolith.launcher.data.ORBIT_CAPACITY
import dev.monolith.launcher.data.moveOrbitFavorite
import dev.monolith.launcher.data.toggleOrbitFavorite
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
internal fun OrbitSettingsScreen(
    apps: List<LaunchableApp>,
    hiddenApps: Set<String>,
    orbitFavorites: List<String>,
    orbitQuery: String,
    orbitPinnedOnly: Boolean,
    onQueryChange: (String) -> Unit,
    onPinnedOnlyChange: (Boolean) -> Unit,
    onOrbitFavoritesChange: (List<String>) -> Unit,
    onDone: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val available = remember(apps, hiddenApps) {
        filterHiddenApps(apps, hiddenApps).sortedBy { it.label.lowercase() }
    }
    val byId = remember(available) { available.associateBy { it.id } }
    val listed = remember(available, byId, orbitFavorites) {
        orbitFavorites.mapNotNull(byId::get) + available.filterNot { it.id in orbitFavorites }
    }
    val filtered = remember(listed, orbitQuery, orbitPinnedOnly, orbitFavorites) {
        val candidates = if (orbitPinnedOnly) {
            listed.filter { it.id in orbitFavorites }
        } else {
            listed
        }
        filterApps(candidates, orbitQuery)
    }
    Column(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Text(stringResource(R.string.reference_customize_orbit),
            fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                stringResource(
                    R.string.reference_selected_count, orbitFavorites.size, ORBIT_CAPACITY
                ),
                color = Muted, fontSize = 13.sp
            )
            TextButton(
                enabled = orbitFavorites.isNotEmpty() || orbitPinnedOnly,
                onClick = { onPinnedOnlyChange(!orbitPinnedOnly) }
            ) {
                Text(
                    stringResource(
                        if (orbitPinnedOnly) R.string.reference_show_all_apps
                        else R.string.reference_pinned_only
                    ),
                    fontSize = 12.sp, maxLines = 1
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        TextField(
            value = orbitQuery,
            onValueChange = { onQueryChange(it) },
            label = { Text(stringResource(R.string.drawer_search_label)) },
            placeholder = { Text(stringResource(R.string.drawer_search_placeholder)) },
            leadingIcon = {
                Icon(painterResource(R.drawable.ic_search), contentDescription = null)
            },
            trailingIcon = if (orbitQuery.isEmpty()) null else ({
                TextButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.drawer_clear_search),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Panel, unfocusedContainerColor = Panel,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
        Spacer(Modifier.height(9.dp))
        val pinnedVisible = filtered.filter { it.id in orbitFavorites }
        val availableVisible = filtered.filterNot { it.id in orbitFavorites }
        LazyColumn(Modifier.weight(1f)) {
            if (filtered.isEmpty()) {
                item {
                    Text(
                        stringResource(
                            if (orbitPinnedOnly && orbitFavorites.isEmpty())
                                R.string.reference_no_pinned_apps
                            else R.string.no_results
                        ),
                        color = Muted, fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            }
            if (pinnedVisible.isNotEmpty()) {
                item {
                    OrbitManagerSectionLabel(
                        stringResource(R.string.reference_pinned_header, pinnedVisible.size)
                    )
                }
                items(pinnedVisible, key = { it.id }) { app ->
                    val position = orbitFavorites.indexOf(app.id)
                    OrbitManagerRow(
                        app = app,
                        pinnedIndex = position,
                        pinnedCount = orbitFavorites.size,
                        canAdd = false,
                        allowReorder = orbitQuery.isBlank(),
                        onMove = { delta ->
                            onOrbitFavoritesChange(
                                moveOrbitFavorite(orbitFavorites, app.id, delta)
                            )
                        },
                        onToggle = {
                            onOrbitFavoritesChange(
                                toggleOrbitFavorite(orbitFavorites, app.id)
                            )
                        }
                    )
                }
            }
            if (availableVisible.isNotEmpty()) {
                item {
                    OrbitManagerSectionLabel(
                        stringResource(R.string.reference_available_header, availableVisible.size)
                    )
                }
                items(availableVisible, key = { it.id }) { app ->
                    OrbitManagerRow(
                        app = app,
                        pinnedIndex = -1,
                        pinnedCount = orbitFavorites.size,
                        canAdd = orbitFavorites.size < ORBIT_CAPACITY,
                        allowReorder = false,
                        onMove = {},
                        onToggle = {
                            onOrbitFavoritesChange(
                                toggleOrbitFavorite(orbitFavorites, app.id)
                            )
                        }
                    )
                }
            }
        }
        OutlinedButton(
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            onClick = { onDone() }
        ) { Text(stringResource(R.string.reference_done)) }
    }
}

@Composable
private fun OrbitManagerSectionLabel(title: String) {
    Text(
        title,
        color = Muted,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = .5.sp,
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 5.dp)
    )
}

@Composable
private fun OrbitManagerRow(
    app: LaunchableApp,
    pinnedIndex: Int,
    pinnedCount: Int,
    canAdd: Boolean,
    allowReorder: Boolean,
    onMove: (Int) -> Unit,
    onToggle: () -> Unit
) {
    val pinned = pinnedIndex >= 0
    val moveUpLabel = stringResource(R.string.reference_move_up, app.label)
    val moveDownLabel = stringResource(R.string.reference_move_down, app.label)
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (pinned) {
            Text(
                (pinnedIndex + 1).toString().padStart(2, '0'),
                modifier = Modifier.width(29.dp),
                color = Muted, fontSize = 12.sp
            )
        }
        Text(
            app.label,
            modifier = Modifier.weight(1f),
            color = Foreground,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (pinned && allowReorder) {
            TextButton(
                onClick = { onMove(-1) },
                enabled = pinnedIndex > 0,
                modifier = Modifier.size(48.dp).semantics {
                    contentDescription = moveUpLabel
                },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("↑", fontSize = 18.sp)
            }
            TextButton(
                onClick = { onMove(1) },
                enabled = pinnedIndex < pinnedCount - 1,
                modifier = Modifier.size(48.dp).semantics {
                    contentDescription = moveDownLabel
                },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("↓", fontSize = 18.sp)
            }
        }
        TextButton(
            enabled = pinned || canAdd,
            onClick = onToggle,
            modifier = Modifier.heightIn(min = 48.dp),
            contentPadding = PaddingValues(horizontal = 7.dp)
        ) {
            Text(
                stringResource(
                    if (pinned) R.string.reference_remove else R.string.reference_add
                ),
                fontSize = 13.sp
            )
        }
    }
}

