package dev.monolith.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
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
    private val refreshCatalog: () -> Unit
) : DefaultLifecycleObserver {
    private var registered = false
    private var owner: LifecycleOwner? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            invalidateIcons(intent.data?.schemeSpecificPart)
            if (owner?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.STARTED) == true) {
                refreshCatalog()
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

    override fun onDestroy(owner: LifecycleOwner) {
        if (registered) {
            context.unregisterReceiver(receiver)
            registered = false
        }
        this.owner = null
    }
}
