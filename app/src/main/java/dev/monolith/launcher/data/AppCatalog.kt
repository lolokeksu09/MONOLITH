package dev.monolith.launcher.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import java.util.Locale

data class LaunchableApp(
    val id: String,
    val label: String,
    val packageName: String,
    val activityName: String,
    val installedAt: Long = 0L
)

fun filterApps(apps: List<LaunchableApp>, query: String): List<LaunchableApp> {
    val needle = query.trim().lowercase(Locale.ROOT)
    return if (needle.isEmpty()) apps else apps.filter {
        it.label.lowercase(Locale.ROOT).contains(needle) ||
            it.packageName.lowercase(Locale.ROOT).contains(needle)
    }
}

/** Keep the previous app list if PackageManager temporarily fails. */
fun retainCatalogOnError(
    previous: List<LaunchableApp>,
    result: Result<List<LaunchableApp>>
): List<LaunchableApp> = result.getOrNull() ?: previous

private val catalogOrder = compareBy<LaunchableApp, String>(String.CASE_INSENSITIVE_ORDER) { it.label }
    .thenBy { it.id }

/** Replace only authoritative package slices, including successful empty slices. */
internal fun mergePackageCatalog(
    previous: List<LaunchableApp>,
    packages: Set<String>,
    changed: List<LaunchableApp>
): List<LaunchableApp> = (previous.filterNot { it.packageName in packages } +
    changed.filter { it.packageName in packages })
    .distinctBy { it.id }.sortedWith(catalogOrder)

class AppCatalog(private val context: Context) {
    private val pm: PackageManager get() = context.packageManager

    fun load(packageName: String? = null): List<LaunchableApp> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        if (packageName != null) launcherIntent.setPackage(packageName)
        @Suppress("DEPRECATION")
        val activities = pm.queryIntentActivities(launcherIntent, 0)
        val installedDates = mutableMapOf<String, Long>()
        return activities.mapNotNull { info ->
            val activity = info.activityInfo ?: return@mapNotNull null
            if (packageName != null && activity.packageName != packageName) return@mapNotNull null
            LaunchableApp(
                id = "${activity.packageName}/${activity.name}",
                label = info.loadLabel(pm).toString(),
                packageName = activity.packageName,
                activityName = activity.name,
                installedAt = installedDates.getOrPut(activity.packageName) {
                    @Suppress("DEPRECATION")
                    runCatching { pm.getPackageInfo(activity.packageName, 0).firstInstallTime }
                        .getOrDefault(0L)
                }
            )
        }.distinctBy { it.id }.sortedWith(catalogOrder)
    }

    fun launch(app: LaunchableApp): Boolean {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setClassName(app.packageName, app.activityName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
