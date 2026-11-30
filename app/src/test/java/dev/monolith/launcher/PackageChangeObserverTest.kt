package dev.monolith.launcher

import android.content.Intent
import android.net.Uri
import android.os.Looper
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@LooperMode(LooperMode.Mode.PAUSED)
class PackageChangeObserverTest {
    private class Owner : LifecycleOwner {
        val registry = LifecycleRegistry(this)
        override val lifecycle: Lifecycle get() = registry
    }

    @Test
    fun packageEventsInvalidateWhileStoppedButRefreshOnlyWhileStarted() {
        val context = RuntimeEnvironment.getApplication()
        val owner = Owner()
        val invalidations = mutableListOf<String?>()
        var refreshes = 0
        owner.lifecycle.addObserver(PackageChangeObserver(
            context, { invalidations.add(it) }, { refreshes++ }
        ))
        fun event(action: String, packageName: String) {
            context.sendBroadcast(Intent(action, Uri.parse("package:$packageName")))
            shadowOf(Looper.getMainLooper()).idle()
        }

        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        try {
            // A new activity cannot assume a process-wide cache remained current
            // during the period with no registered observer.
            assertEquals(listOf<String?>(null), invalidations)
            owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            event(Intent.ACTION_PACKAGE_ADDED, "test.first")
            assertEquals(1, refreshes)
            assertEquals(listOf(null, "test.first"), invalidations)

            owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            event(Intent.ACTION_PACKAGE_REPLACED, "test.second")
            assertEquals(1, refreshes)
            assertEquals(listOf(null, "test.first", "test.second"), invalidations)

            owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            event(Intent.ACTION_PACKAGE_REMOVED, "test.third")
            assertEquals(2, refreshes)
            assertEquals(listOf(null, "test.first", "test.second", "test.third"), invalidations)
        } finally {
            owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        }
        event(Intent.ACTION_PACKAGE_CHANGED, "test.after")
        assertEquals(2, refreshes)
        assertEquals(listOf(null, "test.first", "test.second", "test.third"), invalidations)
    }
}
