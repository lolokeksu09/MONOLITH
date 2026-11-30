package dev.monolith.launcher.ui

import androidx.compose.runtime.mutableStateOf
import dev.monolith.launcher.data.AppSort
import dev.monolith.launcher.data.DrawerProjectionRequest
import dev.monolith.launcher.data.DrawerProjectionResult
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.matchingDrawerApps
import dev.monolith.launcher.data.projectDrawerApps
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DrawerProjectionStateTest {
    @Test
    fun repeatedQueryPublishesNewGenerationWhenIntermediateResultNeverCompletes() {
        val alpha = LaunchableApp("alpha/A", "Alpha", "com.alpha", "A")
        val beta = LaunchableApp("beta/B", "Beta", "com.beta", "B")
        val first = DrawerProjectionRequest(
            apps = listOf(alpha, beta),
            hiddenIds = emptySet(),
            settledQuery = "Alpha",
            searchEnabled = true,
            sort = AppSort.A_Z,
            stats = emptyMap(),
            locale = Locale.ENGLISH
        )
        val intermediate = first.copy(settledQuery = "Beta")
        val repeated = first.copy()
        assertEquals(first, repeated)
        assertNotSame(first, repeated)

        // produceState uses mutableStateOf with structural equality by default.
        val state = mutableStateOf<DrawerProjectionResult?>(
            DrawerProjectionResult(first, projectDrawerApps(first))
        )
        assertEquals(listOf(alpha), matchingDrawerApps(first, state.value))
        assertNull(matchingDrawerApps(intermediate, state.value))
        assertNull(matchingDrawerApps(repeated, state.value))

        val fresh = DrawerProjectionResult(repeated, projectDrawerApps(repeated))
        state.value = fresh
        assertSame(fresh, state.value)
        assertEquals(listOf(alpha), matchingDrawerApps(repeated, state.value))
    }
}
