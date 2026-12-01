package dev.monolith.launcher.data

import android.content.Context
import androidx.core.content.edit

enum class AppIconStyle { ORIGINAL, MONO, INK }

/** Drawer search remains at the top for existing installations; bottom is opt-in. */
enum class DrawerSearchPosition { TOP, BOTTOM }

fun parseDrawerSearchPosition(value: String?): DrawerSearchPosition =
    DrawerSearchPosition.entries.firstOrNull { it.name == value } ?: DrawerSearchPosition.TOP

enum class LauncherMotion { NORMAL, FAST, OFF }

fun parseLauncherMotion(value: String?): LauncherMotion =
    LauncherMotion.entries.firstOrNull { it.name == value } ?: LauncherMotion.NORMAL

data class LauncherPreferences(
    val drawerColumns: Int = 4,
    val showDrawerSearch: Boolean = true,
    val drawerSearchPosition: DrawerSearchPosition = DrawerSearchPosition.TOP,
    val appSort: AppSort = AppSort.A_Z,
    val appIconStyle: AppIconStyle = AppIconStyle.ORIGINAL,
    val orbitDensity: Int = ORBIT_CAPACITY,
    val smartDrawerSearch: Boolean = false,
    val adaptiveOrbit: Boolean = false,
    val homeSwipeGestures: Boolean = true,
    val drawerSwipeDismiss: Boolean = true,
    val orbitHaptics: Boolean = false,
    val drawerAutoFocus: Boolean = false,
    val motion: LauncherMotion = LauncherMotion.NORMAL,
    val launchIntelligence: Boolean = false,
    val drawerQuickNavigation: Boolean = false
)

fun normalizeColumns(value: Int): Int = value.coerceIn(3, 6)

fun normalizeOrbitDensity(value: Int): Int = when (value) {
    8, 12, ORBIT_CAPACITY -> value
    else -> ORBIT_CAPACITY
}

fun parseAppIconStyle(value: String?): AppIconStyle =
    AppIconStyle.entries.firstOrNull { it.name == value } ?: AppIconStyle.ORIGINAL

class LauncherSettingsStore(context: Context) {
    private val prefs =
        context.getSharedPreferences("monolith_settings", Context.MODE_PRIVATE)

    fun read() = LauncherPreferences(
        drawerColumns = normalizeColumns(prefs.getInt("drawer_columns", 4)),
        showDrawerSearch = prefs.getBoolean("show_drawer_search", true),
        drawerSearchPosition = parseDrawerSearchPosition(
            prefs.getString("drawer_search_position", null)
        ),
        appSort = parseAppSort(prefs.getString("app_sort", AppSort.A_Z.name)),
        appIconStyle = parseAppIconStyle(
            prefs.getString("app_icon_style", AppIconStyle.ORIGINAL.name)
        ),
        orbitDensity = normalizeOrbitDensity(
            prefs.getInt("orbit_density", ORBIT_CAPACITY)
        ),
        smartDrawerSearch = prefs.getBoolean("smart_drawer_search", false),
        adaptiveOrbit = prefs.getBoolean("adaptive_orbit", false),
        homeSwipeGestures = prefs.getBoolean("home_swipe_gestures", true),
        drawerSwipeDismiss = prefs.getBoolean("drawer_swipe_dismiss", true),
        orbitHaptics = prefs.getBoolean("orbit_haptics", false),
        drawerAutoFocus = prefs.getBoolean("drawer_auto_focus", false),
        motion = parseLauncherMotion(prefs.getString("launcher_motion", null)),
        launchIntelligence = prefs.getBoolean("launch_intelligence", false),
        drawerQuickNavigation = prefs.getBoolean("drawer_quick_navigation", false)
    )

    fun write(value: LauncherPreferences) {
        prefs.edit {
            putInt("drawer_columns", normalizeColumns(value.drawerColumns))
            putBoolean("show_drawer_search", value.showDrawerSearch)
            putString("drawer_search_position", value.drawerSearchPosition.name)
            putString("app_sort", value.appSort.name)
            putString("app_icon_style", value.appIconStyle.name)
            putInt("orbit_density", normalizeOrbitDensity(value.orbitDensity))
            putBoolean("smart_drawer_search", value.smartDrawerSearch)
            putBoolean("adaptive_orbit", value.adaptiveOrbit)
            putBoolean("home_swipe_gestures", value.homeSwipeGestures)
            putBoolean("drawer_swipe_dismiss", value.drawerSwipeDismiss)
            putBoolean("orbit_haptics", value.orbitHaptics)
            putBoolean("drawer_auto_focus", value.drawerAutoFocus)
            putString("launcher_motion", value.motion.name)
            putBoolean("launch_intelligence", value.launchIntelligence)
            putBoolean("drawer_quick_navigation", value.drawerQuickNavigation)
        }
    }
}
