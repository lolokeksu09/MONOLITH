package dev.monolith.launcher.ui

import android.animation.ValueAnimator
import android.content.Context
import android.media.AudioManager
import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import dev.monolith.launcher.R
import dev.monolith.launcher.data.AppIconStyle
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.orbitHitTargetsEnabled
import dev.monolith.launcher.data.orbitDragTarget
import dev.monolith.launcher.data.orbitPositions
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay

@Composable
fun ReferenceHome(
    apps: List<LaunchableApp>,
    iconStyle: AppIconStyle,
    homeRequestGeneration: Int,
    isDefaultHome: Boolean,
    loading: Boolean,
    loadError: Boolean,
    onRetry: () -> Unit,
    onLaunch: (LaunchableApp) -> Unit,
    onAppActions: (LaunchableApp) -> Unit,
    onAllApps: () -> Unit,
    onSettings: () -> Unit,
    onMakeDefaultHome: () -> Unit,
    editorialApps: List<LaunchableApp> = apps,
    editorialIsRecent: Boolean = false
) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    var orbitOpen by rememberSaveable { mutableStateOf(false) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    val context = LocalContext.current
    val motionDuration = if (ValueAnimator.areAnimatorsEnabled()) 420 else 0

    LaunchedEffect(Unit) {
        while (true) {
            val current = LocalDateTime.now()
            now = current
            val millisIntoMinute = current.second * 1000L + current.nano / 1_000_000L
            delay((60_000L - millisIntoMinute).coerceIn(250L, 60_000L))
        }
    }
    LaunchedEffect(homeRequestGeneration) {
        if (homeRequestGeneration > 0) {
            page = 0
            orbitOpen = false
        }
    }
    BackHandler(enabled = page != 0 || orbitOpen) {
        if (orbitOpen) orbitOpen = false else page = 0
    }

    val openApp: (LaunchableApp) -> Unit = { app ->
        orbitOpen = false
        page = 0
        onLaunch(app)
    }
    val openDrawer: () -> Unit = {
        orbitOpen = false
        onAllApps()
    }
    val pageState = stringResource(R.string.reference_page_state, page + 1, 2)

    Box(
        Modifier.fillMaxSize().background(Ink)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .pointerInput(page, orbitOpen) {
                var dx = 0f
                var dy = 0f
                detectDragGestures(
                    onDragStart = { dx = 0f; dy = 0f },
                    onDrag = { change, drag ->
                        dx += drag.x
                        dy += drag.y
                        change.consume()
                    },
                    onDragEnd = {
                        val horizontal = abs(dx) > abs(dy) * 1.25f && abs(dx) > 70.dp.toPx()
                        if (horizontal) {
                            page = if (dx < 0f) 1 else 0
                            orbitOpen = false
                        } else if (dy < -74.dp.toPx() && abs(dy) > abs(dx)) {
                            openDrawer()
                        }
                    },
                    onDragCancel = { dx = 0f; dy = 0f }
                )
            }
    ) {
        AnimatedContent(
            targetState = page,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (slideInHorizontally(
                    animationSpec = if (motionDuration == 0) tween(0) else spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = 180f
                    ),
                    initialOffsetX = { direction * it / 10 }
                ) + fadeIn(tween(motionDuration * 3 / 4, easing = FastOutSlowInEasing))) togetherWith
                    (slideOutHorizontally(
                        animationSpec = if (motionDuration == 0) tween(0) else spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = 180f
                        ),
                        targetOffsetX = { -direction * it / 10 }
                    ) + fadeOut(tween(motionDuration * 3 / 4, easing = FastOutSlowInEasing)))
            },
            label = "Reference scenes"
        ) { selected ->
            if (selected == 0) {
                MinimalScene(
                    now = now,
                    apps = apps,
                    iconStyle = iconStyle,
                    orbitOpen = orbitOpen,
                    motionDuration = motionDuration,
                    onToggleOrbit = { orbitOpen = !orbitOpen },
                    onLaunch = openApp,
                    onActions = { app ->
                        orbitOpen = false
                        onAppActions(app)
                    },
                    onPlayPause = { sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                    onNext = { sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT) }
                )
            } else {
                EditorialScene(
                    now, editorialApps, iconStyle, openApp, onAppActions,
                    openDrawer, editorialIsRecent
                )
            }
        }

        TextButton(
            onClick = onSettings,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 12.dp)
                .size(48.dp)
        ) {
            Icon(
                painterResource(R.drawable.ic_settings),
                contentDescription = stringResource(R.string.settings),
                tint = Soft.copy(alpha = .72f),
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (loadError) {
                TextButton(onClick = onRetry, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(
                        if (apps.isEmpty()) R.string.catalog_empty_retry
                        else R.string.catalog_stale_retry
                    ), color = Paper, fontSize = 12.sp)
                }
            } else if (loading && apps.isEmpty()) {
                Text(stringResource(R.string.loading), color = Soft, fontSize = 12.sp)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { orbitOpen = false; page = 1-page },
                    modifier = Modifier.semantics {
                        stateDescription = pageState
                    }
                ) {
                    Crossfade(
                        targetState = page,
                        animationSpec = tween(
                            motionDuration * 3 / 4,
                            easing = FastOutSlowInEasing
                        ),
                        label = "Reference page indicator"
                    ) { currentPage ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Purely visual dots; the announced state lives on the button.
                            Text(if (currentPage == 0) "●  ○" else "○  ●",
                                color = Soft, fontSize = 12.sp,
                                modifier = Modifier.clearAndSetSemantics { })
                            Spacer(Modifier.width(9.dp))
                            Text(stringResource(if (currentPage == 0) R.string.reference_editorial
                                                else R.string.reference_minimal),
                                color = Soft, fontSize = 10.sp)
                        }
                    }
                }
                TextButton(onClick = openDrawer) {
                    Text(stringResource(R.string.reference_all_apps), color = Soft,
                        fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
            if (!isDefaultHome) {
                TextButton(onClick = onMakeDefaultHome) {
                    Text(stringResource(R.string.make_default), color = Soft, fontSize = 11.sp)
                }
            }
        }
    }
}

private fun sendMediaKey(context: Context, keyCode: Int) {
    val audio = context.getSystemService(AudioManager::class.java) ?: return
    runCatching {
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }
}
