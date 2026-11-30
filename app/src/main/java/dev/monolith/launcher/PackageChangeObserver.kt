package dev.monolith.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner

/**
 * Observe package changes for the activity lifetime, including stopped periods.
 * Only visible activities request catalog work; onResume covers changes made
 * while stopped. No background service or persistent observer is introduced.
 */
internal class PackageChangeObserver(
    private val context: Context,
    private val invalidateIcons: (String?) -> Unit,
    private val refreshCatalog: (Set<String>?) -> Unit
) : DefaultLifecycleObserver {
    private var registered = false
    private var owner: LifecycleOwner? = null
    private val handler = Handler(Looper.getMainLooper())
    private val pendingPackages = linkedSetOf<String>()
    private var fullRefresh = false
    private var scheduled = false
    private val flush = Runnable {
        scheduled = false
        val packages = if (fullRefresh) null else pendingPackages.toSet()
        pendingPackages.clear()
        fullRefresh = false
        if (owner?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.STARTED) == true) {
            refreshCatalog(packages)
        }
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val name = intent.data?.schemeSpecificPart?.takeIf { it.isNotBlank() }
            invalidateIcons(name)
            if (owner?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.STARTED) == true) {
                if (name == null) fullRefresh = true else pendingPackages += name
                // Fixed batch window, not a trailing debounce: continuous changes
                // cannot postpone refresh indefinitely. Icons invalidate immediately.
                if (!scheduled) {
                    scheduled = true
                    handler.postDelayed(flush, 150L)
                }
            }
        }
    }

    override fun onCreate(owner: LifecycleOwner) {
        this.owner = owner
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        context.registerReceiver(receiver, filter)
        registered = true
        // Cache outlives individual activity instances; cover observer gaps.
        invalidateIcons(null)
    }

    override fun onStop(owner: LifecycleOwner) {
        handler.removeCallbacks(flush)
        scheduled = false
        pendingPackages.clear()
        fullRefresh = false
        // Activity.onResume performs a full recovery scan.
    }

    override fun onDestroy(owner: LifecycleOwner) {
        onStop(owner)
        if (registered) {
            context.unregisterReceiver(receiver)
            registered = false
        }
        this.owner = null
    }
}
