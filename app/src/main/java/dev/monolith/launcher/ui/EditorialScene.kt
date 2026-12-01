package dev.monolith.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.monolith.launcher.R
import dev.monolith.launcher.data.AppIconStyle
import dev.monolith.launcher.data.LaunchableApp
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun EditorialScene(
    now: LocalDateTime,
    apps: List<LaunchableApp>,
    iconStyle: AppIconStyle,
    onLaunch: (LaunchableApp) -> Unit,
    onActions: (LaunchableApp) -> Unit,
    onAllApps: () -> Unit,
    isRecentlyOpened: Boolean
) {
    val locale = Locale.getDefault()
    val dayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEE", locale) }
    val dateFormatter = remember(locale) { DateTimeFormatter.ofPattern("dd MMMM yyyy", locale) }
    val timeFormatter = remember(locale) { DateTimeFormatter.ofPattern("HH:mm", locale) }
    val date = now.toLocalDate()
    val dayShort = remember(date, locale) { date.format(dayFormatter).uppercase(locale) }
    val dateText = remember(date, locale) { date.format(dateFormatter) }
    BoxWithConstraints(Modifier.fillMaxSize().background(Ink)) {
        val fontScale = LocalDensity.current.fontScale
        val layout = remember(maxWidth, maxHeight, fontScale) {
            referencePhoneLayout(maxWidth.value, maxHeight.value, fontScale)
        }
        Image(
            painter = painterResource(R.drawable.editorial_rock),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().background(
            Brush.horizontalGradient(
                0f to Ink.copy(alpha = .99f),
                .43f to Ink.copy(alpha = .76f),
                1f to Ink.copy(alpha = .05f)
            )
        ))
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                0f to Ink.copy(alpha = .14f),
                .7f to Color.Transparent,
                1f to Ink.copy(alpha = .28f)
            )
        ))

        Column(
            modifier = Modifier.align(Alignment.TopStart)
                .padding(start = 28.dp, top = layout.editorialDateTopDp.dp)
        ) {
            Text(
                dateText,
                color = Soft, fontSize = 11.sp, maxLines = 2
            )
            Spacer(Modifier.height(14.dp))
            Box(Modifier.width(48.dp).height(1.dp).background(Dim))
        }

        Column(
            modifier = Modifier.align(Alignment.CenterStart)
                .offset(y = layout.editorialDayOffsetDp.dp)
                .padding(start = 25.dp)
        ) {
            Text(
                dayShort,
                color = Paper,
                fontSize = layout.editorialDayFontSp.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-4).sp,
                maxLines = 1
            )
            Text("—  " + now.format(timeFormatter),
                fontSize = 11.sp, color = Soft, letterSpacing = 1.9.sp)
        }

        Column(
            modifier = Modifier.align(Alignment.BottomStart)
                .padding(start = 28.dp, bottom = layout.editorialBottomDp.dp)
        ) {
            Text(
                stringResource(
                    if (isRecentlyOpened) R.string.reference_recent_apps
                    else R.string.reference_quick_apps
                ),
                fontSize = 10.sp, color = Soft, letterSpacing = 1.8.sp
            )
            Spacer(Modifier.height(13.dp))
            if (apps.isEmpty()) {
                Text(stringResource(R.string.reference_no_quick_apps),
                    color = Soft, fontSize = 12.sp)
                TextButton(
                    onClick = onAllApps,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(stringResource(R.string.reference_browse_all_apps),
                        color = Paper, fontSize = 12.sp)
                }
            } else {
                apps.take(layout.editorialAppLimit).chunked(4).forEach { rowApps ->
                    Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        rowApps.forEach { app ->
                            EditorialShortcut(app, iconStyle, onLaunch, onActions)
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                }
            }
            if (layout.showEditorialGreeting) {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(when(now.hour) {
                        in 5..11 -> R.string.reference_good_morning
                        in 12..17 -> R.string.reference_good_afternoon
                        else -> R.string.reference_good_evening
                    }),
                    color = Paper, fontSize = 11.sp, letterSpacing = 1.5.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun EditorialShortcut(
    app: LaunchableApp,
    iconStyle: AppIconStyle,
    onLaunch: (LaunchableApp) -> Unit,
    onActions: (LaunchableApp) -> Unit
) {
    val bitmap = rememberAppIcon(app, iconStyle)
    Box(
        modifier = Modifier.size(48.dp)
            .semantics { contentDescription = app.label }
            .combinedClickable(
                onClick = { onLaunch(app) },
                onLongClick = { onActions(app) },
                onClickLabel = stringResource(R.string.open_app),
                onLongClickLabel = stringResource(R.string.app_actions)
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.size(42.dp)
                .border(.7.dp, Paper.copy(alpha = .30f), CircleShape)
                .background(Ink.copy(alpha = .22f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(bitmap.asImageBitmap(), contentDescription = null,
                    modifier = Modifier.size(29.dp))
            } else {
                Text(app.label.take(1), color = Paper, fontSize = 14.sp,
                    fontWeight = FontWeight.Medium)
            }
        }
    }
}

