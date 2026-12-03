package dev.monolith.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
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
import dev.monolith.launcher.data.AppSort
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LaunchStats
import dev.monolith.launcher.data.LauncherPreferences

@Composable
internal fun DrawerScreen(
    apps: List<LaunchableApp>,
    visibleApps: List<LaunchableApp>?,
    drawerRequest: DrawerProjectionRequest,
    preferences: LauncherPreferences,
    query: String,
    debouncedQuery: String,
    loading: Boolean,
    loadError: Boolean,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onQueryChange: (String) -> Unit,
    onPreferencesChange: (LauncherPreferences) -> Unit,
    launchAndReturnHome: (LaunchableApp) -> Unit,
    onAppActions: (LaunchableApp) -> Unit,
    launchStats: Map<String, LaunchStats> = drawerRequest.stats,
    onSearchLaunch: (LaunchableApp) -> Unit = launchAndReturnHome
) {
    val latestOnBack by rememberUpdatedState(onBack)
    val gridState = rememberLazyGridState()
    LaunchedEffect(drawerRequest, preferences.drawerColumns) {
        gridState.scrollToItem(0)
    }
    // A letter target belongs to the currently published, unfiltered grid.
    // Replace the target if the result, sort, search or columns change.
    var jumpTarget by remember(drawerRequest, visibleApps, query, preferences.drawerColumns,
        preferences.drawerQuickNavigation) { mutableStateOf<Int?>(null) }
    LaunchedEffect(drawerRequest, visibleApps, query, preferences.drawerColumns,
        preferences.drawerQuickNavigation, jumpTarget) {
        val target = jumpTarget ?: return@LaunchedEffect
        if (preferences.drawerQuickNavigation && query.isBlank() &&
            visibleApps != null && target in visibleApps.indices) {
            gridState.scrollToItem(target)
        }
        jumpTarget = null
    }
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().pointerInput(preferences.drawerSwipeDismiss) {
                if (!preferences.drawerSwipeDismiss) return@pointerInput
                var dy = 0f
                detectVerticalDragGestures(
                    onDragStart = { dy = 0f },
                    onVerticalDrag = { change, distance ->
                        dy += distance
                        change.consume()
                    },
                    onDragEnd = {
                        if (dy > 80.dp.toPx()) { latestOnBack() }
                        dy = 0f
                    },
                    onDragCancel = { dy = 0f }
                )
            },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LauncherControlButton(
                icon = R.drawable.ic_arrow_back,
                description = stringResource(R.string.back_home),
                onClick = onBack,
                tint = Foreground
            )
            // Keep the screen title on one line to restore
            // usable vertical space without shrinking touch targets.
            Text(
                stringResource(R.string.drawer_title),
                modifier = Modifier.weight(1f).padding(start = 10.dp),
                fontSize = 25.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-.5).sp,
                lineHeight = 30.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            LauncherControlButton(
                icon = R.drawable.ic_settings,
                description = stringResource(R.string.settings),
                onClick = onSettings,
                tint = Muted
            )
        }
        Spacer(Modifier.height(8.dp))
        val bottomSearch = preferences.drawerSearchPosition ==
            DrawerSearchPosition.BOTTOM
        // A gesture or IME action can finish after a new input/catalog has arrived.
        // Validate against the latest published grid before attributing a search launch.
        val launchCurrentTile by rememberUpdatedState<(LaunchableApp) -> Unit>({ app ->
            if (!drawerQueryIsSettling(query, debouncedQuery, preferences.showDrawerSearch) &&
                visibleApps?.any { it.id == app.id } == true) {
                if (preferences.showDrawerSearch && query.isNotBlank()) onSearchLaunch(app)
                else launchAndReturnHome(app)
            }
        })
        val launchUniqueSearchMatch: () -> Unit = {
            singleDrawerImeMatch(
                query, debouncedQuery, preferences.showDrawerSearch, visibleApps
            )?.let(launchCurrentTile)
        }
        if (preferences.showDrawerSearch && !bottomSearch) {
            DrawerSearchField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = launchUniqueSearchMatch,
                autoFocus = preferences.drawerAutoFocus
            )
        }
        Spacer(Modifier.height(9.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (visibleApps == null) stringResource(R.string.drawer_updating)
                else pluralStringResource(R.plurals.apps_count, visibleApps.size, visibleApps.size),
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                color = Muted, fontSize = 12.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            if (preferences.drawerQuickNavigation && query.isBlank() &&
                visibleApps != null && visibleApps.isNotEmpty()) {
                DrawerNavigationMenu(
                    apps = visibleApps,
                    request = drawerRequest,
                    launchStats = launchStats,
                    onJump = { jumpTarget = it },
                    onLaunch = launchAndReturnHome
                )
            }
            SortPicker(preferences.appSort) {
                onPreferencesChange(preferences.copy(appSort = it))
            }
        }
        // A cached-list refresh failure differs from a first-load failure.
        // Never claim that cached apps exist, or offer two retries, when empty.
        if (loadError && apps.isNotEmpty()) {
            TextButton(onClick = onRetry) {
                Text(stringResource(R.string.catalog_stale_retry), color = Foreground)
            }
        }
        when {
            loadError && apps.isEmpty() -> {
                Text(stringResource(R.string.catalog_failed), color = Muted)
                TextButton(onClick = onRetry,
                    modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.retry), color = Foreground)
                }
                Spacer(Modifier.weight(1f))
            }
            loading && apps.isEmpty() -> {
                Text(stringResource(R.string.loading), color = Muted)
                Spacer(Modifier.weight(1f))
            }
            visibleApps == null -> {
                // A result is pending. Never show an old filtered list
                // or misreport a still-processing query as no results.
                Spacer(Modifier.weight(1f))
            }
            visibleApps.isEmpty() -> {
                Text(stringResource(R.string.no_results), color = Muted)
                if (preferences.showDrawerSearch && query.isNotBlank()) {
                    TextButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.drawer_clear_search),
                            color = Foreground)
                    }
                }
                Spacer(Modifier.weight(1f))
            }
            else -> LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(preferences.drawerColumns),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(visibleApps, key = { it.id }) { app ->
                    DrawerAppTile(
                        app = app,
                        iconStyle = preferences.appIconStyle,
                        compactLabels = preferences.drawerColumns >= 5,
                        onLaunch = { launchCurrentTile(app) },
                        onActions = { onAppActions(app) }
                    )
                }
            }
        }
        if (preferences.showDrawerSearch && bottomSearch) {
            Spacer(Modifier.height(9.dp))
            DrawerSearchField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = launchUniqueSearchMatch,
                autoFocus = preferences.drawerAutoFocus
            )
        }
    }
}

@Composable
private fun DrawerSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    autoFocus: Boolean
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            focusRequester.requestFocus()
        }
    }
    val searchLabel = stringResource(R.string.drawer_search_label)
    TextField(
        value = query,
        onValueChange = onQueryChange,
        // One accessible placeholder instead of two competing labels. The
        // field retains the same Search IME action and keyboard behavior.
        placeholder = {
            Text(searchLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        leadingIcon = {
            Icon(painterResource(R.drawable.ic_search),
                contentDescription = null, modifier = Modifier.size(20.dp))
        },
        trailingIcon = if (query.isEmpty()) null else ({
            ClearSearchButton(onClear = { onQueryChange("") })
        }),
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            keyboardController?.hide()
            onSearch()
        }),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .focusRequester(focusRequester)
            .semantics { contentDescription = searchLabel },
        colors = TextFieldDefaults.colors(
            focusedTextColor = Foreground,
            unfocusedTextColor = Foreground,
            focusedLabelColor = Foreground,
            unfocusedLabelColor = Muted,
            focusedContainerColor = Panel,
            unfocusedContainerColor = Panel,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppTile(
    app: LaunchableApp,
    iconStyle: AppIconStyle,
    compactLabels: Boolean,
    onLaunch: () -> Unit,
    onActions: () -> Unit
) {
    val bitmap = rememberAppIcon(app, iconStyle)
    Column(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = if (compactLabels) 84.dp else 96.dp)
            .then(if (compactLabels) Modifier.semantics {
                contentDescription = app.label
            } else Modifier)
            .combinedClickable(
            onClickLabel = stringResource(R.string.open_app),
            onLongClickLabel = stringResource(R.string.app_actions),
            onClick = onLaunch,
            onLongClick = onActions
        ).padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(51.dp), contentAlignment = Alignment.Center) {
            if (bitmap != null) {
                Image(
                    bitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp)
                )
            } else {
                Text(app.label.take(1), fontSize = 24.sp, color = Foreground)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            app.label,
            color = Foreground,
            fontSize = if (compactLabels) 12.sp else 13.sp,
            lineHeight = 16.sp,
            // Dense 5/6-column grids should not split long words mid-letter.
            maxLines = if (compactLabels) 1 else 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.heightIn(min = if (compactLabels) 16.dp else 28.dp)
                .then(if (compactLabels) Modifier.clearAndSetSemantics { } else Modifier)
        )
    }
}

@Composable
internal fun SortPicker(selected: AppSort, onChange: (AppSort) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(
            onClick = { open = true },
            modifier = Modifier.widthIn(max = 192.dp)
                .border(.7.dp, Outline, RoundedCornerShape(10.dp))
                .heightIn(min = 48.dp)
        ) {
            Icon(
                painterResource(R.drawable.ic_sort),
                contentDescription = null,
                tint = Muted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(stringResource(sortLabel(selected)), fontSize = 12.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(
            expanded = open, onDismissRequest = { open = false },
            containerColor = Panel
        ) {
            AppSort.entries.forEach { choice ->
                DropdownMenuItem(
                    text = { Text(stringResource(sortLabel(choice))) },
                    onClick = { open = false; if (selected != choice) onChange(choice) },
                    modifier = Modifier.semantics { this.selected = selected == choice }
                )
            }
        }
    }
}

private fun sortLabel(value: AppSort): Int = when (value) {
    AppSort.A_Z -> R.string.sort_az
    AppSort.Z_A -> R.string.sort_za
    AppSort.FREQUENT -> R.string.sort_frequent
    AppSort.LAST_OPENED -> R.string.sort_last_opened
    AppSort.INSTALLED_NEWEST -> R.string.sort_new_install
    AppSort.INSTALLED_OLDEST -> R.string.sort_old_install
}
