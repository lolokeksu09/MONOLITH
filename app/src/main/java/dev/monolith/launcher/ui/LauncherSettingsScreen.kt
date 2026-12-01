package dev.monolith.launcher.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.monolith.launcher.R
import dev.monolith.launcher.data.AppIconStyle
import dev.monolith.launcher.data.DrawerSearchPosition
import dev.monolith.launcher.data.LauncherPreferences
import dev.monolith.launcher.data.LauncherMotion

@Composable
internal fun LauncherSettingsScreen(
    preferences: LauncherPreferences,
    hiddenApps: Set<String>,
    isDefaultHome: Boolean,
    onPreferencesChange: (LauncherPreferences) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onOrbitSettings: () -> Unit,
    onHiddenSettings: () -> Unit,
    onClearHistory: () -> Unit,
    onMakeDefaultHome: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LauncherControlButton(
                icon = R.drawable.ic_arrow_back,
                description = stringResource(R.string.settings_back),
                onClick = onBack,
                iconModifier = Modifier.size(22.dp),
                tint = Foreground
            )
            Spacer(Modifier.width(3.dp))
            Text(
                stringResource(R.string.settings),
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-1).sp
            )
        }
        Spacer(Modifier.height(18.dp))
        // The controls explain themselves; the previous tutorial
        // paragraph created noise on every visit to Settings.
        SettingsSectionHeading(stringResource(R.string.settings_section_appearance))
        Text(stringResource(R.string.appearance_title), color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            AppIconStyle.entries.forEach { style ->
                ChoiceButton(
                    modifier = Modifier.weight(1f),
                    selected = preferences.appIconStyle == style,
                    label = stringResource(iconStyleLabel(style)),
                    onClick = {
                        onPreferencesChange(preferences.copy(appIconStyle = style))
                    }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.appearance_hint), fontSize = 12.sp,
            lineHeight = 17.sp, color = Muted)
        Spacer(Modifier.height(18.dp))
        SettingsSectionHeading(stringResource(R.string.settings_section_orbit))
        Text(stringResource(R.string.orbit_density), color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(8, 12, 15).forEach { density ->
                ChoiceButton(
                    modifier = Modifier.weight(1f),
                    selected = preferences.orbitDensity == density,
                    label = "$density",
                    onClick = {
                        onPreferencesChange(preferences.copy(orbitDensity = density))
                    }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        SettingsAction(
            title = stringResource(R.string.reference_customize_orbit),
            onClick = { onOrbitSettings() }
        )
        SettingsSwitchRow(
            title = stringResource(R.string.adaptive_orbit_toggle),
            checked = preferences.adaptiveOrbit,
            onCheckedChange = { onPreferencesChange(preferences.copy(adaptiveOrbit = it)) }
        )
        Text(stringResource(R.string.adaptive_orbit_hint), color = Muted, fontSize = 12.sp)
        SettingsSwitchRow(
            title = stringResource(R.string.launch_intelligence_toggle),
            checked = preferences.launchIntelligence,
            onCheckedChange = { onPreferencesChange(preferences.copy(launchIntelligence = it)) }
        )
        Text(stringResource(R.string.launch_intelligence_hint), color = Muted, fontSize = 12.sp)
        SettingsSwitchRow(
            title = stringResource(R.string.orbit_haptics_toggle),
            checked = preferences.orbitHaptics,
            onCheckedChange = { onPreferencesChange(preferences.copy(orbitHaptics = it)) }
        )
        Spacer(Modifier.height(18.dp))
        SettingsSectionHeading(stringResource(R.string.settings_section_catalog))
        SettingsSwitchRow(
            title = stringResource(R.string.drawer_search_toggle),
            checked = preferences.showDrawerSearch,
            onCheckedChange = {
                onPreferencesChange(preferences.copy(showDrawerSearch = it))
            }
        )
        if (preferences.showDrawerSearch) {
            SettingsSwitchRow(
                title = stringResource(R.string.smart_drawer_search_toggle),
                checked = preferences.smartDrawerSearch,
                onCheckedChange = { onPreferencesChange(preferences.copy(smartDrawerSearch = it)) }
            )
            Text(stringResource(R.string.smart_drawer_search_hint), color = Muted, fontSize = 12.sp)
            SettingsSwitchRow(
                title = stringResource(R.string.drawer_auto_focus_toggle),
                checked = preferences.drawerAutoFocus,
                onCheckedChange = { onPreferencesChange(preferences.copy(drawerAutoFocus = it)) }
            )
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.drawer_search_position),
                color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                DrawerSearchPosition.entries.forEach { position ->
                    ChoiceButton(
                        modifier = Modifier.weight(1f),
                        selected = preferences.drawerSearchPosition == position,
                        label = stringResource(
                            if (position == DrawerSearchPosition.TOP)
                                R.string.drawer_search_top
                            else R.string.drawer_search_bottom
                        ),
                        onClick = {
                            onPreferencesChange(
                                preferences.copy(drawerSearchPosition = position)
                            )
                        }
                    )
                }
            }
        }
        SettingsSwitchRow(
            title = stringResource(R.string.drawer_quick_navigation_toggle),
            checked = preferences.drawerQuickNavigation,
            onCheckedChange = { onPreferencesChange(preferences.copy(drawerQuickNavigation = it)) }
        )
        Text(stringResource(R.string.drawer_quick_navigation_hint), color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.drawer_columns), color = Muted, fontSize = 13.sp)
        Row(modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (3..6).forEach { columns ->
                ChoiceButton(
                    modifier = Modifier.weight(1f),
                    selected = preferences.drawerColumns == columns,
                    label = "$columns",
                    onClick = {
                        onPreferencesChange(preferences.copy(drawerColumns = columns))
                    }
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.default_sort), color = Muted)
            SortPicker(preferences.appSort) {
                onPreferencesChange(preferences.copy(appSort = it))
            }
        }
        Text(stringResource(R.string.tracked_launches_only),
            fontSize = 12.sp, lineHeight = 17.sp, color = Muted)
        Spacer(Modifier.height(18.dp))
        SettingsSectionHeading(stringResource(R.string.settings_section_interaction))
        SettingsSwitchRow(
            title = stringResource(R.string.home_swipe_gestures_toggle),
            checked = preferences.homeSwipeGestures,
            onCheckedChange = { onPreferencesChange(preferences.copy(homeSwipeGestures = it)) }
        )
        SettingsSwitchRow(
            title = stringResource(R.string.drawer_swipe_dismiss_toggle),
            checked = preferences.drawerSwipeDismiss,
            onCheckedChange = { onPreferencesChange(preferences.copy(drawerSwipeDismiss = it)) }
        )
        Text(stringResource(R.string.launcher_motion_title), color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            LauncherMotion.entries.forEach { motion ->
                ChoiceButton(
                    modifier = Modifier.weight(1f),
                    selected = preferences.motion == motion,
                    label = stringResource(when (motion) {
                        LauncherMotion.NORMAL -> R.string.launcher_motion_normal
                        LauncherMotion.FAST -> R.string.launcher_motion_fast
                        LauncherMotion.OFF -> R.string.launcher_motion_off
                    }),
                    onClick = { onPreferencesChange(preferences.copy(motion = motion)) }
                )
            }
        }
        Text(stringResource(R.string.launcher_motion_hint), color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        SettingsSectionHeading(stringResource(R.string.settings_section_system))
        SettingsAction(
            title = stringResource(R.string.manage_hidden_apps, hiddenApps.size),
            onClick = { onHiddenSettings() }
        )
        Spacer(Modifier.height(8.dp))
        SettingsAction(
            title = stringResource(R.string.clear_launches),
            onClick = { onClearHistory() }
        )
        Spacer(Modifier.height(10.dp))
        if (!isDefaultHome) {
            SettingsAction(
                title = stringResource(R.string.make_default),
                onClick = onMakeDefaultHome
            )
        }
        Spacer(Modifier.height(10.dp))
        TextButton(
            onClick = { onHome() },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Text(stringResource(R.string.back_home),
                fontSize = 13.sp, color = Muted)
        }
    }
}

@Composable
private fun SettingsSectionHeading(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title, color = Foreground, fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = (-.15).sp
        )
        Spacer(Modifier.width(16.dp))
        Box(Modifier.weight(1f).height(1.dp).background(Outline))
    }
}

/**
 * One 56dp tap target for the entire preference, not only the small switch.
 * A single toggleable parent supplies Switch semantics for TalkBack and
 * avoids competing click handlers on the text and thumb.
 */
@Composable
private fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, modifier = Modifier.weight(1f).padding(end = 16.dp),
            fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun SettingsAction(title: String, onClick: () -> Unit) {
    // Flat, full-width action row; keep native button semantics and >=48dp hit area.
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(10.dp),
        border = null,
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent, contentColor = Foreground
        ),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, modifier = Modifier.weight(1f), fontSize = 14.sp,
                fontWeight = FontWeight.Medium)
            Text("›", color = Muted, fontSize = 21.sp)
        }
    }
}

@Composable
private fun ChoiceButton(
    modifier: Modifier = Modifier,
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier.heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) Foreground else Panel)
            .border(1.dp, if (selected) Foreground else Outline, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label, color = if (selected) Background else Foreground,
            fontSize = 13.sp, fontWeight = FontWeight.Medium,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

private fun iconStyleLabel(value: AppIconStyle): Int = when (value) {
    AppIconStyle.ORIGINAL -> R.string.icon_original
    AppIconStyle.MONO -> R.string.icon_mono
    AppIconStyle.INK -> R.string.icon_ink
}

