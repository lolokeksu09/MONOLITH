package dev.monolith.launcher

internal const val FULL_CATALOG_FRESHNESS_MS = 30_000L

/** Only uninterrupted foreground resumes may reuse a recently validated catalog.
 * Stopped/created recovery is never skipped, even when a scan is already pending.
 */
internal fun shouldRefreshOnResume(
    recoveryRequired: Boolean,
    loadError: Boolean,
    scanActive: Boolean,
    lastFullScanElapsed: Long?,
    nowElapsed: Long
): Boolean {
    if (recoveryRequired || loadError) return true
    if (scanActive) return false
    val previous = lastFullScanElapsed ?: return true
    return nowElapsed < previous || nowElapsed - previous >= FULL_CATALOG_FRESHNESS_MS
}
