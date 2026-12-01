package dev.monolith.launcher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import dev.monolith.launcher.R
import dev.monolith.launcher.data.AppIconStyle
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.orbitHitTargetsEnabled
import dev.monolith.launcher.data.orbitDragTarget
import dev.monolith.launcher.data.orbitPositions
import dev.monolith.launcher.data.OrbitPoint
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MinimalScene(
    now: LocalDateTime,
    apps: List<LaunchableApp>,
    iconStyle: AppIconStyle,
    orbitOpen: Boolean,
    motionDuration: Int,
    onOpenOrbit: () -> Unit,
    onCloseOrbit: () -> Unit,
    onLaunch: (LaunchableApp) -> Unit,
    onActions: (LaunchableApp) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit
) {
    val orbitProgress = animateFloatAsState(
        targetValue = if (orbitOpen) 1f else 0f,
        animationSpec = if (motionDuration == 0) tween(0) else spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = launcherMotionStiffness(motionDuration)
        ),
        label = "Orbit expansion"
    )
    val orbitStateDescription = stringResource(
        if (orbitOpen) R.string.reference_orbit_expanded
        else R.string.reference_orbit_collapsed
    )
    val orbitToggleLabel = stringResource(R.string.reference_orbit_toggle)
    // Drag selection is transient: neither app order nor user settings change.
    val draggedOrbitIndex = remember(orbitOpen, apps) { mutableStateOf<Int?>(null) }
    // Only threshold crossings change composition; individual frames move
    // the existing nodes in layout and graphics layers.
    val centerReady by remember(orbitProgress) {
        derivedStateOf(structuralEqualityPolicy()) { orbitProgress.value <= .62f }
    }
    val latestOrbitOpen by rememberUpdatedState(orbitOpen)
    val latestLaunch by rememberUpdatedState(onLaunch)

    BoxWithConstraints(Modifier.fillMaxSize().background(Ink)) {
        val fontScale = LocalDensity.current.fontScale
        val layout = remember(maxWidth, maxHeight, fontScale) {
            referencePhoneLayout(maxWidth.value, maxHeight.value, fontScale)
        }
        if (orbitOpen) {
            val dismissLabel = stringResource(R.string.reference_dismiss_orbit)
            // Full-screen dismiss layer sits BEHIND media controls and shortcuts,
            // preserving their own click actions and swipe gestures. It only
            // exists while expanded; the closed HOME stays non-interactive
            // outside the explicit 48dp center trigger.
            Box(
                modifier = Modifier.fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = dismissLabel,
                        onClick = onCloseOrbit
                    )
                    .semantics { contentDescription = dismissLabel }
            )
        }
        Column(
            modifier = Modifier.align(Alignment.TopStart).fillMaxWidth()
                .padding(start = 28.dp, top = layout.mediaTopDp.dp, end = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(stringResource(R.string.reference_media), color = Paper,
                        fontSize = 12.sp, fontWeight = FontWeight.Medium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                MediaControl(
                    R.drawable.ic_play_arrow,
                    stringResource(R.string.reference_play_pause),
                    onPlayPause
                )
                MediaControl(
                    R.drawable.ic_skip_next,
                    stringResource(R.string.reference_next_track),
                    onNext
                )
            }
        }

        // One optical timepiece instead of a duplicated rotated clock.
        AnimatedVisibility(
            visible = !orbitOpen,
            modifier = Modifier.align(Alignment.TopStart)
                .padding(start = 29.dp, top = layout.clockTopDp.dp, end = 24.dp),
            enter = fadeIn(tween(launcherMotionMillis(180, motionDuration))),
            exit = fadeOut(tween(launcherMotionMillis(140, motionDuration)))
        ) {
            val locale = Locale.getDefault()
            val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("HH:mm", locale) }
            val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEEE, d MMMM", locale) }
            Column {
                Text(
                    "MONOLITH", color = Hint, fontSize = 11.sp,
                fontWeight = FontWeight.Medium, letterSpacing = 2.4.sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                now.format(timeFormatter),
                color = Paper, fontSize = layout.clockFontSp.sp,
                lineHeight = layout.clockLineSp.sp,
                fontWeight = FontWeight.Light, letterSpacing = (-3.8).sp,
                maxLines = 1
            )
            if (layout.showClockDate) {
                Text(
                    now.format(dateFormatter),
                    color = Soft, fontSize = 13.sp, lineHeight = 19.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            }
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Original 0.21 icon spacing and size; keep the 48dp hit targets.
            val orbitScale = minOf(1f, (maxWidth.value - 28f) / 295f).coerceAtLeast(.92f)
            Box(
                modifier = Modifier.size(304.dp),
                contentAlignment = Alignment.Center
            ) {
                OrbitCluster(
                    apps, iconStyle, orbitOpen, orbitScale, orbitProgress, onLaunch, onActions
                )
                // A legible label explains the central 48dp action without
                // expanding its hit box into the surrounding Orbit icons.
                if (!orbitOpen) {
                    Text(
                        stringResource(R.string.reference_open_orbit),
                        modifier = Modifier.align(Alignment.Center).offset(y = 38.dp),
                        color = Paper.copy(alpha = .86f), fontSize = 12.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                // Do not block a single app at (0, 0) once the Orbit opens.
                // During collapse, wait until the center indicator is visible.
                if (!orbitOpen && centerReady) {
                    Box(
                        modifier = Modifier.size(48.dp)
                            .semantics {
                                stateDescription = orbitStateDescription
                                contentDescription = orbitToggleLabel
                                role = Role.Button
                            }
                            .combinedClickable(
                                onClick = onOpenOrbit,
                                onLongClick = onOpenOrbit,
                                onClickLabel = orbitToggleLabel,
                                onLongClickLabel = orbitToggleLabel
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(
                            Modifier.size(42.dp).graphicsLayer {
                                alpha = (1f - orbitProgress.value * 1.6f).coerceIn(0f, 1f)
                                scaleX = 1f + orbitProgress.value * .18f
                                scaleY = scaleX
                            }
                        ) {
                            // ~34dp visible ring inside the original 42dp canvas;
                            // the actual touch target remains exactly 48dp.
                            drawCircle(Soft.copy(alpha = .86f),
                                radius = size.minDimension * .41f,
                                style = Stroke(width = 1.5.dp.toPx()))
                            drawCircle(Paper.copy(alpha = .96f), radius = 2.6.dp.toPx())
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = orbitOpen,
                modifier = Modifier.align(Alignment.Center).offset(y = 176.dp),
                enter = fadeIn(tween(
                    launcherMotionMillis(220, motionDuration),
                    easing = FastOutSlowInEasing
                )),
                exit = fadeOut(tween(
                    launcherMotionMillis(180, motionDuration),
                    easing = FastOutSlowInEasing
                ))
            ) {
                Row(
                    modifier = Modifier.semantics {
                        stateDescription = orbitStateDescription
                        role = Role.Button
                    }.clickable(enabled = orbitOpen, onClick = onCloseOrbit)
                        // Optional one-stroke selection starts ONLY after a long
                        // press on the existing Collapse control. Ordinary taps,
                        // Orbit icons, and Android HOME swipes remain independent.
                        .pointerInput(apps, orbitScale, orbitOpen) {
                            // AnimatedVisibility retains this row during exit.
                            // Cancel any drag as soon as the Orbit closes.
                            if (!orbitOpen) return@pointerInput
                            detectDragGesturesAfterLongPress(
                                onDragStart = { draggedOrbitIndex.value = null },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val density = this.density
                                    draggedOrbitIndex.value = orbitDragTarget(
                                        count = apps.size,
                                        xDp = (change.position.x - size.width / 2f) / density,
                                        // The Collapse row is 176dp BELOW Orbit center.
                                        yDp = (change.position.y - size.height / 2f) / density +
                                            176f,
                                        orbitScale = orbitScale,
                                        progress = orbitProgress.value,
                                        expanded = latestOrbitOpen
                                    )
                                },
                                onDragEnd = {
                                    val index = draggedOrbitIndex.value
                                    draggedOrbitIndex.value = null
                                    if (orbitHitTargetsEnabled(latestOrbitOpen, orbitProgress.value)) {
                                        index?.let { apps.getOrNull(it) }?.let(latestLaunch)
                                    }
                                },
                                onDragCancel = { draggedOrbitIndex.value = null }
                            )
                        }
                        .height(48.dp).padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = null,
                        tint = Soft,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.reference_close_orbit),
                        color = Soft, fontSize = 11.sp, letterSpacing = 1.sp
                    )
                }
            }
            // Read high-frequency selection only in the preview's restart scope.
            OrbitDragPreview(apps, draggedOrbitIndex,
                Modifier.align(Alignment.Center).offset(y = 224.dp).padding(horizontal = 30.dp))
        }

        AnimatedVisibility(
            visible = !orbitOpen && apps.isNotEmpty() && layout.showQuickApps,
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(bottom = layout.quickAppsBottomDp.dp),
            enter = fadeIn(tween(launcherMotionMillis(160, motionDuration))),
            exit = fadeOut(tween(launcherMotionMillis(120, motionDuration)))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(R.string.reference_quick_apps),
                    color = Soft, fontSize = 10.sp,
                    fontWeight = FontWeight.Medium, letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    apps.take(4).forEach { app ->
                        EditorialShortcut(app, iconStyle, onLaunch, onActions)
                    }
                }
            }
        }

    }
}

@Composable
private fun OrbitDragPreview(
    apps: List<LaunchableApp>, selection: State<Int?>, modifier: Modifier
) {
    val target = selection.value?.let(apps::getOrNull) ?: return
    Text(target.label, modifier = modifier, color = Paper, fontSize = 12.sp,
        maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun OrbitCluster(
    apps: List<LaunchableApp>,
    iconStyle: AppIconStyle,
    expanded: Boolean,
    orbitScale: Float,
    progress: State<Float>,
    onLaunch: (LaunchableApp) -> Unit,
    onActions: (LaunchableApp) -> Unit
) {
    val positions = remember(apps.size) { orbitPositions(apps.size) }
     val visible by remember(progress, expanded) {
        derivedStateOf(structuralEqualityPolicy()) {
            expanded || progress.value.coerceIn(0f, 1f) > .001f
        }
    }
    val hitTargetsEnabled by remember(progress, expanded) {
        derivedStateOf(structuralEqualityPolicy()) {
            orbitHitTargetsEnabled(expanded, progress.value.coerceIn(0f, 1f))
        }
    }
    positions.forEachIndexed { index, point ->
        key(apps[index].id) {
            OrbitIconSlot(apps, index, point, iconStyle, visible, hitTargetsEnabled,
                orbitScale, progress, onLaunch, onActions)
        }
    }
}

/** Separate restart scope for each bitmap completion. Keep the existing warm
 * icon request even when collapsed; only visible slots emit touch/layout nodes.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OrbitIconSlot(
    apps: List<LaunchableApp>, index: Int, point: OrbitPoint,
    iconStyle: AppIconStyle, visible: Boolean, hitTargetsEnabled: Boolean,
    orbitScale: Float, progress: State<Float>,
    onLaunch: (LaunchableApp) -> Unit, onActions: (LaunchableApp) -> Unit
) {
    val app = apps[index]
    val bitmap = rememberAppIcon(apps[index], iconStyle)
    if (visible) {
        Box(
            modifier = Modifier
                .offset {
                    val local = progress.value.coerceIn(0f, 1f)
                    IntOffset(
                        (point.x * orbitScale * local).dp.roundToPx(),
                        (point.y * orbitScale * local).dp.roundToPx()
                    )
                }
                .zIndex(index.toFloat())
                .size(48.dp)
                .graphicsLayer {
                    val local = progress.value.coerceIn(0f, 1f)
                    alpha = (local * 1.35f).coerceIn(0f, 1f)
                    scaleX = .80f + .20f * local
                    scaleY = scaleX
                }
                .semantics { contentDescription = app.label }
                .combinedClickable(
                    enabled = hitTargetsEnabled,
                    onClick = { onLaunch(app) },
                    onLongClick = { onActions(app) },
                    onClickLabel = stringResource(R.string.open_app),
                    onLongClickLabel = stringResource(R.string.app_actions)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(bitmap.asImageBitmap(), contentDescription = null,
                    modifier = Modifier.size(38.dp))
            } else {
                Text(app.label.take(1), fontSize = 18.sp, color = Paper)
            }
        }
    }
}

@Composable
private fun MediaControl(iconRes: Int, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(48.dp).semantics { contentDescription = description }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(iconRes),
            contentDescription = null,
            tint = Paper,
            modifier = Modifier.size(22.dp)
        )
    }
}

