package dev.monolith.launcher.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.monolith.launcher.R

/** Launcher-owned control artwork, not installed application icons. */
@Composable
internal fun LauncherControlButton(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
    tint: Color? = null
) {
    TextButton(onClick = onClick, modifier = modifier.size(48.dp)) {
        Icon(
            painterResource(icon),
            contentDescription = description,
            modifier = iconModifier,
            tint = tint ?: LocalContentColor.current
        )
    }
}

@Composable
internal fun ClearSearchButton(onClear: () -> Unit, modifier: Modifier = Modifier) {
    LauncherControlButton(
        icon = R.drawable.ic_close,
        description = stringResource(R.string.drawer_clear_search),
        onClick = onClear,
        modifier = modifier,
        iconModifier = Modifier.size(18.dp)
    )
}
