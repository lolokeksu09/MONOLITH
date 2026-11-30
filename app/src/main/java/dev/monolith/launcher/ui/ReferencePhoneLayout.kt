package dev.monolith.launcher.ui

// Geometry only: avoid moving icons, altering persistence or changing gestures.
// Screen dimensions are the safeDrawing area of the Reference scene, in dp.
internal data class ReferencePhoneLayout(
    val compact: Boolean,
    val mediaTopDp: Int,
    val clockTopDp: Int,
    val clockFontSp: Float,
    val clockLineSp: Float,
    val showClockDate: Boolean,
    val showQuickApps: Boolean,
    val quickAppsBottomDp: Int,
    val editorialDateTopDp: Int,
    val editorialDayOffsetDp: Int,
    val editorialDayFontSp: Float,
    val editorialBottomDp: Int,
    val editorialAppLimit: Int,
    val showEditorialGreeting: Boolean
)

internal fun referencePhoneLayout(
    widthDp: Float,
    heightDp: Float,
    fontScale: Float
): ReferencePhoneLayout {
    val width = widthDp.takeIf { it.isFinite() && it > 0f } ?: 320f
    val height = heightDp.takeIf { it.isFinite() && it > 0f } ?: 600f
    val scale = fontScale.takeIf { it.isFinite() && it > 0f } ?: 1f
    val compact = height < 700f || width < 360f || scale >= 1.25f
    val short = height < 590f
    // Fit the large HH:mm clock without reducing its contrast or hiding time.
    val clockFont = minOf(
        if (compact) 64f else 78f,
        ((width - 56f).coerceAtLeast(120f) / (3.0f * scale))
    ).coerceAtLeast(28f)
    return ReferencePhoneLayout(
        compact = compact,
        mediaTopDp = if (compact) 20 else 32,
        clockTopDp = when {
            short -> 82
            compact && scale >= 1.6f -> 92
            compact -> 106
            else -> 142
        },
        clockFontSp = clockFont,
        clockLineSp = clockFont + 6f,
        showClockDate = !short || scale < 1.3f,
        showQuickApps = !short,
        quickAppsBottomDp = when {
            height < 700f -> 138
            height < 760f -> 169
            else -> 215
        },
        editorialDateTopDp = if (compact) 28 else 44,
        editorialDayOffsetDp = if (compact) -75 else -94,
        editorialDayFontSp = minOf(
            if (compact) 76f else 96f,
            width * .27f / scale
        ).coerceAtLeast(26f),
        editorialBottomDp = if (compact) 138 else 144,
        editorialAppLimit = if (compact) 4 else 8,
        showEditorialGreeting = !short && scale < 1.6f
    )
}


