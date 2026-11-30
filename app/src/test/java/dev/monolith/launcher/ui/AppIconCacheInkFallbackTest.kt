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
}
