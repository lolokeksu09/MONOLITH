package dev.monolith.launcher.data

import java.util.Locale

/**
 * Immutable inputs for the expensive drawer catalog computation.
 *
 * Creation and change detection happen on the UI thread; filtering, Unicode
 * collation and sorting execute on Dispatchers.Default in the Compose caller.
 */
data class DrawerProjectionRequest(
    val apps: List<LaunchableApp>,
    val hiddenIds: Set<String>,
    val settledQuery: String,
    val searchEnabled: Boolean,
    val sort: AppSort,
    val stats: Map<String, LaunchStats>,
    val locale: Locale,
    val smartSearch: Boolean = false,
    val intelligenceScores: Map<String, Int> = emptyMap()
)

/**
 * A completion belongs to one request generation. Keep reference equality:
 * snapshot state must publish a new completion even when its request inputs
 * and projected apps equal those of an earlier, retained completion.
 */
class DrawerProjectionResult(
    val request: DrawerProjectionRequest,
    val apps: List<LaunchableApp>
)

fun projectDrawerApps(request: DrawerProjectionRequest): List<LaunchableApp> =
    projectDrawerApps(request, null)

internal fun projectDrawerApps(
    request: DrawerProjectionRequest,
    indexCache: SmartAppIndexCache?
): List<LaunchableApp> {
    val query = effectiveDrawerQuery(request.settledQuery, request.searchEnabled)
    if (!request.smartSearch || query.isBlank()) {
        val visible = filterHiddenApps(request.apps, request.hiddenIds)
        return sortApps(filterApps(visible, query), request.sort, request.stats, request.locale)
    }
    // Preserve the selected sort as the stable tie-break within each relevance group.
    val index = indexCache?.forCatalog(request.apps) ?: SmartAppIndex(request.apps)
    val ranked = index.matches(query, request.hiddenIds)
    return ranked.groupBy { it.relevance }.toSortedMap().values.flatMap { group ->
        // Personalize only inside an existing relevance tier; literal ranking stays authoritative.
        sortApps(group.map { it.app }, request.sort, request.stats, request.locale)
            .sortedByDescending { request.intelligenceScores[it.id] ?: 0 }
    }
}

/**
 * A previous result may still be retained by produceState while a new request
 * is processing. Reject it, particularly when an app has just been hidden.
 *
 * Identity is deliberate: even a structurally equal re-request is a new
 * generation and must not receive an older completion.
 * null = processing; emptyList() = completed with no matches.
 */
fun matchingDrawerApps(
    request: DrawerProjectionRequest,
    completed: DrawerProjectionResult?
): List<LaunchableApp>? = completed?.takeIf { it.request === request }?.apps
