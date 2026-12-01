package dev.monolith.launcher.data

import java.text.Collator
import java.util.Locale
import java.util.PriorityQueue

/** Usage order is based only on successful launches made through MONOLITH. */
enum class AppSort {
    A_Z, Z_A, FREQUENT, LAST_OPENED, INSTALLED_NEWEST, INSTALLED_OLDEST
}

fun parseAppSort(value: String?): AppSort =
    AppSort.entries.firstOrNull { it.name == value } ?: AppSort.A_Z

data class LaunchStats(val count: Long = 0L, val lastOpened: Long = 0L)

/** Deterministic tie-breakers; installedAt=0 means Android has no installation timestamp. */
fun sortApps(
    apps: List<LaunchableApp>,
    sort: AppSort,
    stats: Map<String, LaunchStats> = emptyMap(),
    locale: Locale = Locale.getDefault()
): List<LaunchableApp> = apps.sortedWith(appComparator(sort, stats, locale))

private fun appComparator(
    sort: AppSort,
    stats: Map<String, LaunchStats>,
    locale: Locale
): Comparator<LaunchableApp> {
    val collator = Collator.getInstance(locale).apply { strength = Collator.PRIMARY }
    val alpha = Comparator<LaunchableApp> { a, b ->
        val byLabel = collator.compare(a.label, b.label)
        if (byLabel != 0) byLabel else a.id.compareTo(b.id)
    }
    return Comparator<LaunchableApp> { a, b ->
        fun fallback(n: Int): Int = if (n != 0) n else alpha.compare(a, b)
        when (sort) {
            AppSort.A_Z -> alpha.compare(a, b)
            AppSort.Z_A -> -alpha.compare(a, b)
            AppSort.FREQUENT -> {
                val aa = stats[a.id]
                val bb = stats[b.id]
                fallback(compareValues(bb?.count ?: 0L, aa?.count ?: 0L).takeIf { it != 0 }
                    ?: compareValues(bb?.lastOpened ?: 0L, aa?.lastOpened ?: 0L))
            }
            AppSort.LAST_OPENED -> fallback(compareValues(
                stats[b.id]?.lastOpened ?: 0L, stats[a.id]?.lastOpened ?: 0L
            ))
            AppSort.INSTALLED_NEWEST -> fallback(compareValues(b.installedAt, a.installedAt))
            AppSort.INSTALLED_OLDEST -> {
                // Unknown dates always remain last in both installation modes.
                val x = if (a.installedAt <= 0) Long.MAX_VALUE else a.installedAt
                val y = if (b.installedAt <= 0) Long.MAX_VALUE else b.installedAt
                fallback(compareValues(x, y))
            }
        }
    }
}

/**
 * Return the same stable prefix as sortApps without sorting the entire catalog
 * when HOME needs only a handful of results. The input index breaks exact
 * comparator ties, preserving the original stable-sort order.
 */
internal fun topSortedApps(
    apps: List<LaunchableApp>,
    sort: AppSort,
    limit: Int,
    stats: Map<String, LaunchStats> = emptyMap(),
    locale: Locale = Locale.getDefault()
): List<LaunchableApp> {
    if (limit <= 0 || apps.isEmpty()) return emptyList()
    if (limit >= apps.size) return sortApps(apps, sort, stats, locale)
    val comparator = appComparator(sort, stats, locale)
    val order = Comparator<IndexedValue<LaunchableApp>> { a, b ->
        val comparison = comparator.compare(a.value, b.value)
        if (comparison != 0) comparison else a.index.compareTo(b.index)
    }
    // Worst retained item at the head; only better candidates replace it.
    val best = PriorityQueue(limit, order.reversed())
    apps.forEachIndexed { index, app ->
        val candidate = IndexedValue(index, app)
        if (best.size < limit) {
            best.add(candidate)
        } else if (order.compare(candidate, best.peek()) < 0) {
            best.poll()
            best.add(candidate)
        }
    }
    return best.sortedWith(order).map { it.value }
}
