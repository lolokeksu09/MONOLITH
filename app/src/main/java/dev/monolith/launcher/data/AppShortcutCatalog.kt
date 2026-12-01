package dev.monolith.launcher.data

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process

/** App-published task identity; never invent actions or expose another user profile. */
data class AppTaskShortcut(val id: String, val label: String)

internal class AppShortcutCatalog(context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    fun load(app: LaunchableApp, limit: Int = MAX_VISIBLE_SHORTCUTS): List<AppTaskShortcut> {
        val service = launcherApps ?: return emptyList()
        return try {
            if (!service.hasShortcutHostPermission()) return emptyList()
            val query = LauncherApps.ShortcutQuery()
                .setPackage(app.packageName)
                .setActivity(ComponentName(app.packageName, app.activityName))
                .setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST)
            service.getShortcuts(query, Process.myUserHandle()).orEmpty()
                .filter { it.isEnabled }
                .sortedWith(compareBy({ it.rank }, { it.id }))
                .mapNotNull { item ->
                    val label = item.shortLabel?.toString()?.trim().orEmpty()
                    if (label.isBlank()) null else AppTaskShortcut(item.id, label)
                }
                .distinctBy { it.id }
                .take(limit.coerceIn(0, MAX_SHORTCUT_CANDIDATES))
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: IllegalStateException) {
            emptyList()
        } catch (_: IllegalArgumentException) {
            emptyList()
        }
    }

    fun launch(app: LaunchableApp, shortcutId: String): Boolean {
        val service = launcherApps ?: return false
        return try {
            if (!service.hasShortcutHostPermission()) return false
            service.startShortcut(app.packageName, shortcutId, null, null, Process.myUserHandle())
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalStateException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }
}
