package dev.monolith.launcher.data

import java.text.Normalizer
import java.util.Locale

internal data class RankedAppMatch(val app: LaunchableApp, val relevance: Int)

private val marks = Regex("\\p{M}+")
private val separators = Regex("[^\\p{L}\\p{N}]+")
private const val LATIN_KEYS = "qwertyuiop[]asdfghjkl;'zxcvbnm,.`"
private const val CYRILLIC_KEYS = "йцукенгшщзхъфывапролджэячсмитьбюё"
private val transliteration = mapOf(
    'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d",
    'е' to "e", 'ё' to "e", 'ж' to "zh", 'з' to "z", 'и' to "i",
    'й' to "y", 'к' to "k", 'л' to "l", 'м' to "m", 'н' to "n",
    'о' to "o", 'п' to "p", 'р' to "r", 'с' to "s", 'т' to "t",
    'у' to "u", 'ф' to "f", 'х' to "kh", 'ц' to "ts", 'ч' to "ch",
    'ш' to "sh", 'щ' to "shch", 'ъ' to "", 'ы' to "y", 'ь' to "",
    'э' to "e", 'ю' to "yu", 'я' to "ya"
)

// Preserve Russian й (including canonically decomposed input); its breve
// distinguishes a letter, unlike optional accents in Latin labels. Keep ё/е
// tolerance and existing transliteration/layout behavior.
private fun fold(value: String): String = marks.replace(
    Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace("и\u0306", "й"), ""
).trim()

private fun tokens(value: String): List<String> =
    separators.split(value).filter { it.isNotBlank() }

private fun latin(value: String): String = buildString {
    value.forEach { append(transliteration[it] ?: it.toString()) }
}

private fun layout(value: String, from: String, to: String): String = buildString {
    value.forEach { char ->
        val index = from.indexOf(char)
        append(if (index >= 0) to[index] else char)
    }
}

/** Precompute immutable per-label search fields; reused across queries. */
private class SearchLabel(val text: String) {
    val words = tokens(text)
    val initials = words.joinToString("") { it.take(1) }

    fun rank(query: SearchQuery): Int? {
        val needle = query.text
        if (needle.isBlank()) return null
        if (text == needle) return 0
        if (text.startsWith(needle)) return 1
        if (query.words.isNotEmpty() && query.words.all { q -> words.any { it.startsWith(q) } }) return 2
        if (text.contains(needle)) return 3
        if (query.initialsEligible && words.size > 1 && initials.startsWith(needle)) return 5
        return null
    }
}

private class SearchQuery(val text: String) {
    val words = tokens(text)
    val initialsEligible = text.length >= 2 && text.all { it.isLetterOrDigit() }
}

private class SearchEntry(val app: LaunchableApp) {
    val rawLabel = Normalizer.normalize(app.label.lowercase(Locale.ROOT), Normalizer.Form.NFC)
    val rawPackage = app.packageName.lowercase(Locale.ROOT)
    val label = SearchLabel(fold(app.label))
    val foldedPackage = fold(app.packageName)
    val latinLabel = SearchLabel(fold(latin(rawLabel)))
}

/** One prepared catalog, no query history. Hidden IDs are applied at lookup time. */
internal class SmartAppIndex(apps: List<LaunchableApp>) {
    private val entries = apps.map(::SearchEntry)

    fun matches(query: String, hiddenIds: Set<String> = emptySet()): List<RankedAppMatch> {
        val raw = Normalizer.normalize(query.trim().lowercase(Locale.ROOT), Normalizer.Form.NFC)
        val needle = SearchQuery(fold(raw))
        if (needle.text.isBlank()) {
            return entries.asSequence().filter { it.app.id !in hiddenIds }
                .map { it.app }.toList().let { filterApps(it, query) }
                .map { RankedAppMatch(it, 0) }
        }
        val latinNeedle = SearchQuery(fold(latin(raw)))
        val corrected = listOf(
            fold(layout(raw, LATIN_KEYS, CYRILLIC_KEYS)),
            fold(layout(raw, CYRILLIC_KEYS, LATIN_KEYS))
        ).filter { it != needle.text && it.isNotBlank() }.distinct().map(::SearchQuery)
        return entries.mapNotNull { entry ->
            if (entry.app.id in hiddenIds) return@mapNotNull null
            val literal = entry.label.rank(needle)
            val rawMatch = entry.rawLabel.contains(raw) || entry.rawPackage.contains(raw)
            val relevance = when {
                literal != null && literal < 5 -> literal
                entry.foldedPackage.contains(needle.text) || rawMatch -> 4
                literal != null -> literal
                raw.length >= 2 && latinNeedle.text.isNotBlank() &&
                    entry.latinLabel.rank(latinNeedle) != null -> 6
                raw.length >= 2 && corrected.any { entry.label.rank(it) != null } -> 7
                else -> null
            }
            relevance?.let { RankedAppMatch(entry.app, it) }
        }
    }
}

/** Composition-owned single-entry cache; callers access on the worker dispatcher.
 * A new catalog replaces the old prepared index. Equal immutable snapshots reuse it.
 */
internal class SmartAppIndexCache {
    private var catalog: List<LaunchableApp>? = null
    private var index: SmartAppIndex? = null

    @Synchronized
    fun forCatalog(apps: List<LaunchableApp>): SmartAppIndex {
        val current = index
        if (current != null && catalog == apps) return current
        val prepared = SmartAppIndex(apps)
        catalog = apps.toList()
        index = prepared
        return prepared
    }
}

internal fun smartAppMatches(apps: List<LaunchableApp>, query: String): List<RankedAppMatch> =
    SmartAppIndex(apps).matches(query)
