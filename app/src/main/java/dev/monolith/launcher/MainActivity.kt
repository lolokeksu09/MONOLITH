package dev.monolith.launcher

import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.ui.AppIconCache
import dev.monolith.launcher.ui.ICON_CACHE_MIN_KIB
import dev.monolith.launcher.ui.ICON_CACHE_REDUCED_KIB
import dev.monolith.launcher.ui.MonolithScreen

/** Android HOME entry point. Legacy desktop, Dock and widget state is not modified or cleared. */
class MainActivity : ComponentActivity() {
    private lateinit var model: LauncherViewModel
    private var isDefaultHome by mutableStateOf(false)
    private var homeRequestGeneration by mutableIntStateOf(0)
    private var needsCatalogRecovery = true
    private var memoryBudgetJob: Job? = null
    private val homeRoleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultHome = checkDefaultHome()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        model = ViewModelProvider(this)[LauncherViewModel::class.java]
        lifecycle.addObserver(PackageChangeObserver(this, AppIconCache::invalidate, model::refreshChangedPackages))

        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            MonolithScreen(
                apps = state.apps,
                preferences = state.preferences,
                homeRequestGeneration = homeRequestGeneration,
                launchStats = state.launchStats,
                intelligenceEvents = state.intelligenceEvents,
                hiddenApps = state.hiddenApps,
                orbitFavorites = state.orbitFavorites,
                loading = state.loading,
                loadError = state.loadError,
                isDefaultHome = isDefaultHome,
                onRetry = model::refreshApps,
                onMakeDefaultHome = ::requestDefaultHome,
                onLaunch = { app ->
                    if (!model.launchApp(app)) {
                        Toast.makeText(this, R.string.launch_failed, Toast.LENGTH_SHORT).show()
                        model.refreshApps()
                    }
                },
                onAppInfo = ::openAppInfo,
                loadAppShortcuts = model::loadAppShortcuts,
                onLaunchShortcut = { app, shortcut ->
                    if (!model.launchShortcut(app, shortcut.id)) {
                        Toast.makeText(this, R.string.shortcut_launch_failed, Toast.LENGTH_SHORT).show()
                        model.refreshApps()
                    }
                },
                onOrbitFavoritesChange = model::setOrbitFavorites,
                onPreferencesChange = model::setPreferences,
                onHideApp = model::hide,
                onUnhideApp = model::unhide,
                onClearLaunchHistory = {
                    model.clearLaunchHistory()
                    Toast.makeText(this, R.string.usage_cleared, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeRequestGeneration++
        }
    }

    private fun openAppInfo(app: LaunchableApp) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(Uri.fromParts("package", app.packageName, null))
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.app_info_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        isDefaultHome = checkDefaultHome()
        model.refreshOnResume(needsCatalogRecovery)
        needsCatalogRecovery = false
        memoryBudgetJob?.cancel()
        memoryBudgetJob = lifecycleScope.launch {
            val budget = withContext(Dispatchers.IO) {
                AppIconCache.readForegroundBudget(applicationContext)
            }
            if (budget != null) AppIconCache.resizeBudget(budget)
        }
    }

    override fun onPause() {
        memoryBudgetJob?.cancel()
        super.onPause()
    }

    override fun onStop() {
        needsCatalogRecovery = true
        super.onStop()
        AppIconCache.resizeBudget(minOf(AppIconCache.budgetKiB(), ICON_CACHE_REDUCED_KIB))
    }

    @Suppress("DEPRECATION")
    override fun onLowMemory() {
        memoryBudgetJob?.cancel()
        super.onLowMemory()
        AppIconCache.resizeBudget(ICON_CACHE_MIN_KIB)
    }

    private fun checkDefaultHome(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roles = getSystemService(RoleManager::class.java)
            if (roles?.isRoleAvailable(RoleManager.ROLE_HOME) == true) {
                return roles.isRoleHeld(RoleManager.ROLE_HOME)
            }
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        @Suppress("DEPRECATION")
        val resolved = packageManager.resolveActivity(homeIntent, 0)
        return resolved?.activityInfo?.packageName == packageName
    }

    private fun requestDefaultHome() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roles = getSystemService(RoleManager::class.java)
            if (roles?.isRoleAvailable(RoleManager.ROLE_HOME) == true &&
                !roles.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                homeRoleLauncher.launch(roles.createRequestRoleIntent(RoleManager.ROLE_HOME))
                return
            }
        }
        try {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

}
