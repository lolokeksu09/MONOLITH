package dev.monolith.launcher.ui

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import dev.monolith.launcher.data.AppIconStyle
import dev.monolith.launcher.data.LaunchableApp
import java.util.concurrent.CountDownLatch
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests the exact bitmap acceptance/fallback boundary, not only a preference
 * setting. Physical app-specific adaptive icons still require Lenovo QA.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppIconCacheInkFallbackTest {
    @Test fun bitmapBudgetShrinksAndPreservesCurrentRenderContract() {
        AppIconCache.invalidate(null)
        AppIconCache.resizeBudget(ICON_CACHE_NORMAL_KIB)
        try {
            val apps = (1..12).map { LaunchableApp("test.budget$it/Main", "App $it", "test.budget$it", "Main") }
            val bitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888)
            apps.forEach { app ->
                assertSame(bitmap, AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 256) { bitmap })
            }
            assertTrue(AppIconCache.retainedKiB() > ICON_CACHE_MIN_KIB)
            AppIconCache.resizeBudget(ICON_CACHE_MIN_KIB)
            assertEquals(ICON_CACHE_MIN_KIB, AppIconCache.budgetKiB())
            assertTrue(AppIconCache.retainedKiB() <= ICON_CACHE_MIN_KIB)
            assertSame(bitmap, AppIconCache.loadRenderedIcon(apps.last(), AppIconStyle.ORIGINAL, 256) {
                error("Most recent entry should survive budget shrink")
            })
            assertSame(bitmap, AppIconCache.loadRenderedIcon(apps.first(), AppIconStyle.ORIGINAL, 256) { bitmap })
            assertTrue(AppIconCache.retainedKiB() <= ICON_CACHE_MIN_KIB)
        } finally {
            AppIconCache.invalidate(null)
            AppIconCache.resizeBudget(ICON_CACHE_NORMAL_KIB)
        }
    }

    @Test fun transparentNativeMonochromeFallsBackToUnalteredSource() {
        val result = renderInkWithOriginalFallback(
            ColorDrawable(Color.RED),
            ColorDrawable(Color.TRANSPARENT),
            64
        )
        assertEquals(Color.RED, result.getPixel(32, 32))
    }

    @Test fun missingNativeMonochromePreservesExistingOriginalFallback() {
        val result = renderInkWithOriginalFallback(
            ColorDrawable(Color.BLUE),
            null,
            64
        )
        assertEquals(Color.BLUE, result.getPixel(32, 32))
    }

    @Test fun visibleNativeMonochromeRetainsInkTint() {
        val result = renderInkWithOriginalFallback(
            ColorDrawable(Color.RED),
            ColorDrawable(Color.WHITE),
            64
        )
        assertTrue(containsVisibleInkArtwork(result))
        assertEquals(0xFFF4F3F0.toInt(), result.getPixel(32, 32))
    }

    @Test fun barelyVisibleNoiseDoesNotPassAsValidInkArtwork() {
        val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.TRANSPARENT)
        assertFalse(containsVisibleInkArtwork(bitmap))
        bitmap.setPixel(32, 32, Color.WHITE)
        assertFalse(containsVisibleInkArtwork(bitmap))
        for (x in 20..28) for (y in 20..28) bitmap.setPixel(x, y, Color.WHITE)
        assertTrue(containsVisibleInkArtwork(bitmap))
    }

    @Test fun almostTransparentMonochromeIsNotRecognizable() {
        val result = renderInkWithOriginalFallback(
            ColorDrawable(Color.GREEN),
            ColorDrawable(Color.argb(4, 255, 255, 255)),
            64
        )
        assertEquals(Color.GREEN, result.getPixel(32, 32))
    }

    @Test fun invalidatedInFlightIconCannotRepopulateCache() {
        val app = LaunchableApp("test.cache/Activity", "Cache", "test.cache", "Activity")
        val old = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val fresh = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        AppIconCache.invalidate(app.packageName)
        try {
            val stale = AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) {
                // Invalidate after the cache miss, before rendering completes.
                AppIconCache.invalidate(app.packageName)
                old
            }
            assertNull(stale)
            assertSame(fresh, AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) { fresh })
            assertSame(fresh, AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) {
                error("Fresh bitmap should already be cached")
            })
        } finally {
            AppIconCache.invalidate(app.packageName)
        }
    }

    @Test fun packageInvalidationPreservesOtherCachedIconsAndStyleKeys() {
        val first = LaunchableApp("test.first/Activity", "First", "test.first", "Activity")
        val second = LaunchableApp("test.second/Activity", "Second", "test.second", "Activity")
        val original = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val mono = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val other = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val replacement = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        AppIconCache.invalidate(first.packageName)
        AppIconCache.invalidate(second.packageName)
        try {
            assertSame(original, AppIconCache.loadRenderedIcon(first, AppIconStyle.ORIGINAL, 64) { original })
            assertSame(mono, AppIconCache.loadRenderedIcon(first, AppIconStyle.MONO, 64) { mono })
            assertSame(other, AppIconCache.loadRenderedIcon(second, AppIconStyle.ORIGINAL, 64) { other })
            AppIconCache.invalidate(first.packageName)
            assertSame(other, AppIconCache.loadRenderedIcon(second, AppIconStyle.ORIGINAL, 64) {
                error("Unrelated cached icon should remain")
            })
            assertSame(replacement, AppIconCache.loadRenderedIcon(first, AppIconStyle.ORIGINAL, 64) { replacement })
            assertSame(mono, AppIconCache.loadRenderedIcon(first, AppIconStyle.MONO, 64) { mono })
        } finally {
            AppIconCache.invalidate(first.packageName)
            AppIconCache.invalidate(second.packageName)
        }
    }

    @Test fun fullInvalidationRejectsInFlightIconAndAllowsFreshRender() {
        val app = LaunchableApp("test.full/Activity", "Full", "test.full", "Activity")
        val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        AppIconCache.invalidate(null)
        try {
            assertNull(AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) {
                AppIconCache.invalidate(null)
                bitmap
            })
            assertSame(bitmap, AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) { bitmap })
        } finally {
            AppIconCache.invalidate(app.packageName)
        }
    }

    @Test fun simultaneousMissesShareOneRender() {
        val app = LaunchableApp("test.shared/Activity", "Shared", "test.shared", "Activity")
        val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val renders = AtomicInteger()
        val first = FutureTask<Bitmap?> {
            AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) {
                renders.incrementAndGet()
                entered.countDown()
                check(release.await(10, TimeUnit.SECONDS))
                bitmap
            }
        }
        val second = FutureTask<Bitmap?> {
            AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) {
                renders.incrementAndGet()
                bitmap
            }
        }
        val worker = Thread(first)
        val follower = Thread(second)
        AppIconCache.invalidate(app.packageName)
        try {
            worker.start()
            assertTrue(entered.await(5, TimeUnit.SECONDS))
            follower.start()
            // Observe the follower joining the active flight before releasing it.
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
            while (!second.isDone && follower.state != Thread.State.WAITING &&
                System.nanoTime() < deadline) {
                Thread.sleep(1)
            }
            assertEquals(Thread.State.WAITING, follower.state)
            assertFalse(second.isDone)
            release.countDown()
            assertSame(bitmap, first.get(5, TimeUnit.SECONDS))
            assertSame(bitmap, second.get(5, TimeUnit.SECONDS))
            assertEquals(1, renders.get())
        } finally {
            release.countDown()
            worker.join(5000)
            follower.join(5000)
            AppIconCache.invalidate(app.packageName)
        }
    }

    @Test fun unrelatedInvalidationDoesNotDiscardRenderingOrChangeItsRevision() {
        val app = LaunchableApp("test.render/Activity", "Render", "test.render", "Activity")
        val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        AppIconCache.invalidate(null)
        try {
            val before = AppIconCache.revisionFor(app.packageName)
            assertSame(bitmap, AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) {
                AppIconCache.invalidate("test.unrelated")
                assertEquals(before, AppIconCache.revisionFor(app.packageName))
                bitmap
            })
            assertSame(bitmap, AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) {
                error("Unrelated invalidation must preserve the rendered bitmap")
            })
            AppIconCache.invalidate(app.packageName)
            assertTrue(before != AppIconCache.revisionFor(app.packageName))
        } finally {
            AppIconCache.invalidate(null)
        }
    }

    @Test fun failedRenderDoesNotPreventRetry() {
        val app = LaunchableApp("test.retry/Activity", "Retry", "test.retry", "Activity")
        val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        AppIconCache.invalidate(app.packageName)
        try {
            assertNull(AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) { null })
            val failure = IllegalStateException("render failure")
            try {
                AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) { throw failure }
                org.junit.Assert.fail("Expected render failure")
            } catch (actual: IllegalStateException) {
                assertSame(failure, actual)
            }
            assertSame(bitmap, AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) { bitmap })
        } finally {
            AppIconCache.invalidate(app.packageName)
        }
    }

    @Test fun revisionCapRollsGlobalEpochWithoutPublishingOldInFlightArt() {
        val app = LaunchableApp("test.cap/Activity", "Cap", "test.cap", "Activity")
        val stale = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val fresh = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        AppIconCache.invalidate(null)
        try {
            val before = AppIconCache.revisionFor(null)
            repeat(AppIconCache.MAX_PACKAGE_REVISIONS) { index ->
                AppIconCache.invalidate("test.cap.$index")
            }
            assertEquals(before, AppIconCache.revisionFor(null))
            assertNull(AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) {
                AppIconCache.invalidate("test.cap.overflow")
                stale
            })
            assertTrue(before != AppIconCache.revisionFor(null))
            assertSame(fresh, AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) { fresh })
        } finally {
            AppIconCache.invalidate(null)
        }
    }

    @Test fun backgroundTrimCannotIncreasePreviouslyReducedCache() {
        val before = AppIconCache.budgetKiB()
        try {
            AppIconCache.resizeBudget(ICON_CACHE_NORMAL_KIB)
            val application = org.robolectric.RuntimeEnvironment.getApplication()
            application.onTrimMemory(android.content.ComponentCallbacks2.TRIM_MEMORY_BACKGROUND)
            assertEquals(ICON_CACHE_MIN_KIB, AppIconCache.budgetKiB())
            AppIconCache.shrinkBudget(ICON_CACHE_REDUCED_KIB)
            application.onTrimMemory(android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN)
            assertEquals(ICON_CACHE_MIN_KIB, AppIconCache.budgetKiB())
        } finally {
            AppIconCache.resizeBudget(before)
        }
    }

    @Test fun invalidationStartsFreshFlightBeforeOldRenderCompletes() {
        val app = LaunchableApp("test.generations/Activity", "Generations", "test.generations", "Activity")
        val old = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val fresh = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        AppIconCache.invalidate(app.packageName)
        try {
            assertNull(AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) {
                AppIconCache.invalidate(app.packageName)
                assertSame(fresh, AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) { fresh })
                old
            })
            assertSame(fresh, AppIconCache.loadRenderedIcon(app, AppIconStyle.ORIGINAL, 64) {
                error("Fresh generation must remain cached")
            })
        } finally {
            AppIconCache.invalidate(app.packageName)
        }
    }
}
