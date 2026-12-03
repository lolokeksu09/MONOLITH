package dev.monolith.launcher.ui

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toBitmap
import dev.monolith.launcher.data.AppIconStyle
import dev.monolith.launcher.data.LaunchableApp
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class IconCacheKey(
    val appId: String,
    val style: AppIconStyle,
    val sizePx: Int
) {
    val storageKey = "$appId|${style.name}|$sizePx"
}

/** Package icon loading and bitmap rendering stay off the Compose main thread. */
object AppIconCache {
    private val cache = object : LruCache<String, Bitmap>(ICON_CACHE_NORMAL_KIB) {
        override fun sizeOf(key: String, value: Bitmap): Int =
            ((value.allocationByteCount.toLong() + 1023L) / 1024L).toInt().coerceAtLeast(1)
    }

    /** Limits only retained bitmaps, not images currently displayed by Compose. */
    internal fun resizeBudget(kib: Int) {
        synchronized(cache) {
            val bounded = kib.coerceIn(ICON_CACHE_MIN_KIB, ICON_CACHE_NORMAL_KIB)
            if (cache.maxSize() != bounded) cache.resize(bounded)
        }
    }

    /** Background/pressure signals may only reduce the current budget.
     * A fresh foreground memory check is the only lifecycle path that grows it.
     */
    internal fun shrinkBudget(kib: Int) {
        synchronized(cache) {
            val bounded = kib.coerceIn(ICON_CACHE_MIN_KIB, ICON_CACHE_NORMAL_KIB)
            if (bounded < cache.maxSize()) cache.resize(bounded)
        }
    }

    internal fun budgetKiB(): Int = synchronized(cache) { cache.maxSize() }
    internal fun retainedKiB(): Int = synchronized(cache) { cache.size() }

    internal fun refreshMemoryBudget(context: Context) {
        val manager = context.getSystemService(ActivityManager::class.java) ?: return
        val info = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(info)
        resizeBudget(iconCacheForegroundBudget(manager.isLowRamDevice, info.lowMemory))
    }

    // Guarded by the same monitor as cache entries; render work stays outside it.
    internal const val MAX_PACKAGE_REVISIONS = 512
    private var cacheGeneration = 0L
    private val packageGenerations = mutableMapOf<String, Long>()
    private class RenderFlight(val generation: Long, val packageGeneration: Long,
        val packageName: String, val task: FutureTask<Bitmap?>)
    private val inFlight = mutableMapOf<String, RenderFlight>()

    var revision by mutableIntStateOf(0)
        private set
    private val packageRevisions = mutableStateMapOf<String, Int>()

    internal fun revisionFor(packageName: String?): Pair<Int, Int> =
        revision to (packageName?.let { packageRevisions[it] } ?: 0)

    internal fun peek(app: LaunchableApp, style: AppIconStyle, sizePx: Int): Bitmap? =
        synchronized(cache) {
            cache.get(IconCacheKey(app.id, style, sizePx.coerceIn(48, 256)).storageKey)
        }

    fun load(
        context: Context,
        app: LaunchableApp,
        style: AppIconStyle = AppIconStyle.ORIGINAL,
        sizePx: Int = 96
    ): Bitmap? = loadRenderedIcon(app, style, sizePx) { boundedSize ->
        runCatching {
            val drawable = context.packageManager.getActivityIcon(
                ComponentName(app.packageName, app.activityName)
            )
            when (style) {
                AppIconStyle.ORIGINAL -> drawable.toBitmap(
                    width = boundedSize,
                    height = boundedSize,
                    config = Bitmap.Config.ARGB_8888
                )
                AppIconStyle.MONO -> renderMonochrome(drawable, boundedSize)
                AppIconStyle.INK -> renderInkWithOriginalFallback(
                    drawable, nativeInkDrawable(drawable), boundedSize
                )
            }
        }.getOrNull()
    }

    /** Cache misses may render concurrently with package broadcasts. */
    internal fun loadRenderedIcon(
        app: LaunchableApp,
        style: AppIconStyle,
        sizePx: Int,
        render: (Int) -> Bitmap?
    ): Bitmap? {
        val boundedSize = sizePx.coerceIn(48, 256)
        val key = IconCacheKey(app.id, style, boundedSize).storageKey
        val flight = synchronized(cache) {
            cache.get(key)?.let { return it }
            inFlight.getOrPut(key) {
                RenderFlight(cacheGeneration, packageGenerations[app.packageName] ?: 0L,
                    app.packageName, FutureTask<Bitmap?> { render(boundedSize) })
            }
        }
        // FutureTask runs the renderer at most once. Other IO workers requesting
        // the same key share its result, without holding the cache monitor.
        try {
            flight.task.run()
            val bitmap = flight.task.get() ?: return null
            return synchronized(cache) {
                if (flight.generation != cacheGeneration ||
                    flight.packageGeneration != (packageGenerations[flight.packageName] ?: 0L)) {
                    // Package changes detach old flights; never publish stale art.
                    null
                } else {
                    cache.get(key) ?: bitmap.also { cache.put(key, it) }
                }
            }
        } catch (failure: ExecutionException) {
            throw (failure.cause ?: failure)
        } finally {
            synchronized(cache) {
                // An interrupted follower must not detach a running renderer;
                // an old generation must not remove its replacement.
                if (flight.task.isDone && inFlight[key] === flight) {
                    inFlight.remove(key)
                }
            }
        }
    }

    /** Invoked on main thread when apps are installed, upgraded or removed. */
    fun invalidate(packageName: String?) {
        val full = synchronized(cache) {
            // A long-lived launcher can observe many distinct packages.
            // Roll the global epoch at the cap rather than evict a per-package
            // generation while an old render can still publish.
            val reset = packageName == null ||
                (packageName !in packageGenerations && packageGenerations.size >= MAX_PACKAGE_REVISIONS)
            if (reset) {
                cacheGeneration++
                packageGenerations.clear()
                inFlight.clear()
                cache.evictAll()
            } else {
                val name = requireNotNull(packageName)
                packageGenerations[name] = (packageGenerations[name] ?: 0L) + 1L
                inFlight.entries.removeAll { it.value.packageName == name }
                cache.snapshot().keys.filter { it.startsWith("$name/") }
                    .forEach(cache::remove)
            }
            reset
        }
        if (full) {
            revision++
            packageRevisions.clear()
        } else {
            val name = requireNotNull(packageName)
            packageRevisions[name] = (packageRevisions[name] ?: 0) + 1
        }
    }
}

private fun nativeInkDrawable(drawable: Drawable): Drawable? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        drawable is AdaptiveIconDrawable
    ) drawable.monochrome else null

/**
 * Some adaptive-icon monochrome layers render nearly transparent. The icon
 * renderer must not cache an empty INK bitmap as a successful application
 * icon. Fallback uses the untouched activity icon, matching the existing
 * fallback for apps that have no monochrome layer.
 */
internal fun renderInkWithOriginalFallback(
    original: Drawable,
    monochrome: Drawable?,
    sizePx: Int
): Bitmap {
    val candidate = monochrome?.let { mono ->
        runCatching { renderInk(mono, sizePx) }.getOrNull()
    }
    if (candidate != null && containsVisibleInkArtwork(candidate)) return candidate
    return original.toBitmap(
        width = sizePx,
        height = sizePx,
        config = Bitmap.Config.ARGB_8888
    )
}

/**
 * Check cached monochrome output once, off the UI thread. At least 1/512 of
 * the pixels must have useful opacity; isolated transparent/noise pixels do
 * not count as recognizable icon artwork.
 */
internal fun containsVisibleInkArtwork(bitmap: Bitmap): Boolean {
    if (bitmap.width <= 0 || bitmap.height <= 0) return false
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    val required = (pixels.size / 512).coerceAtLeast(4)
    var visible = 0
    for (pixel in pixels) {
        if ((pixel ushr 24) >= 48 && ++visible >= required) return true
    }
    return false
}

private fun renderMonochrome(drawable: Drawable, sizePx: Int): Bitmap =
    renderDrawable(drawable, sizePx, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
    })

/**
 * Applying a PorterDuff color filter to a saveLayer paint is not consistent
 * across renderers (notably in bitmap unit tests). Tint the native alpha mask
 * explicitly, retaining its exact alpha channel and changing INK mode only.
 */
private fun renderInk(drawable: Drawable, sizePx: Int): Bitmap {
    val bitmap = renderDrawable(drawable, sizePx, Paint(Paint.ANTI_ALIAS_FLAG))
    val pixels = IntArray(sizePx * sizePx)
    bitmap.getPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
    val inkRgb = 0x00F4F3F0
    for (i in pixels.indices) {
        pixels[i] = (pixels[i] and 0xFF000000.toInt()) or inkRgb
    }
    bitmap.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
    return bitmap
}

private fun renderDrawable(drawable: Drawable, sizePx: Int, paint: Paint): Bitmap {
    val result = createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(result)
    drawable.setBounds(0, 0, sizePx, sizePx)
    val layer = canvas.saveLayer(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), paint)
    drawable.draw(canvas)
    canvas.restoreToCount(layer)
    return result
}

@Composable
fun rememberAppIcon(
    app: LaunchableApp?,
    style: AppIconStyle = AppIconStyle.ORIGINAL,
    sizeDp: Int = 48
): Bitmap? {
    val context = LocalContext.current.applicationContext
    val density = LocalDensity.current.density
    val sizePx = (sizeDp.coerceIn(24, 96) * density).roundToInt().coerceIn(48, 256)
    val generation by remember(app?.packageName) {
        derivedStateOf { AppIconCache.revisionFor(app?.packageName) }
    }
    // A changed identity/style/density/generation must not display the bitmap
    // retained by an earlier produceState request. Reuse an exact cache hit
    // immediately; otherwise let only this keyed slot publish its IO result.
    val icon = remember(app?.id, style, sizePx, generation) {
        mutableStateOf(app?.let { AppIconCache.peek(it, style, sizePx) })
    }
    LaunchedEffect(app?.id, style, sizePx, generation) {
        if (app != null && icon.value == null) {
            icon.value = withContext(Dispatchers.IO) {
                AppIconCache.load(context, app, style, sizePx)
            }
        }
    }
    return icon.value
}
