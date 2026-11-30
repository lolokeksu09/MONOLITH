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

private fun fold(value: String): String = marks.replace(
    Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD), ""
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

/** Lower is better; no fuzzy edit-distance guesses. Literal matches are retained. */
private fun labelRank(label: String, query: String): Int? {
    if (query.isBlank()) return null
    if (label == query) return 0
    if (label.startsWith(query)) return 1
    val words = tokens(label)
    val queryWords = tokens(query)
    if (queryWords.isNotEmpty() && queryWords.all { q -> words.any { it.startsWith(q) } }) return 2
    if (label.contains(query)) return 3
    if (query.length >= 2 && query.all { it.isLetterOrDigit() } &&
        words.size > 1 && words.joinToString("") { it.take(1) }.startsWith(query)) return 5
    return null
}

internal fun smartAppMatches(apps: List<LaunchableApp>, query: String): List<RankedAppMatch> {
    val raw = query.trim().lowercase(Locale.ROOT)
    val needle = fold(raw)
    if (needle.isBlank()) return filterApps(apps, query).map { RankedAppMatch(it, 0) }
    val latinNeedle = fold(latin(raw))
    val corrected = listOf(
        fold(layout(raw, LATIN_KEYS, CYRILLIC_KEYS)),
        fold(layout(raw, CYRILLIC_KEYS, LATIN_KEYS))
    ).filter { it != needle && it.isNotBlank() }.distinct()
    return apps.mapNotNull { app ->
        val label = fold(app.label)
        val pkg = fold(app.packageName)
        val literal = labelRank(label, needle)
        val rawMatch = app.label.lowercase(Locale.ROOT).contains(raw) ||
            app.packageName.lowercase(Locale.ROOT).contains(raw)
        val relevance = when {
            literal != null && literal < 5 -> literal
            pkg.contains(needle) || rawMatch -> 4
            literal != null -> literal
            raw.length >= 2 && latinNeedle.isNotBlank() &&
                labelRank(fold(latin(app.label.lowercase(Locale.ROOT))), latinNeedle) != null -> 6
            raw.length >= 2 && corrected.any { labelRank(label, it) != null } -> 7
            else -> null
        }
        relevance?.let { RankedAppMatch(app, it) }
    }
}
