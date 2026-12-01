package dev.monolith.launcher.data

import dev.monolith.launcher.ui.singleDrawerImeMatch
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertNotSame
import org.junit.Test

class AdaptiveLauncherTest {
    private fun app(id: String, label: String = id) =
        LaunchableApp(id, label, "com.$id", "Main")

    private fun request(apps: List<LaunchableApp>, query: String, smart: Boolean = true,
        hidden: Set<String> = emptySet(), enabled: Boolean = true,
        sort: AppSort = AppSort.A_Z) = DrawerProjectionRequest(
        apps, hidden, query, enabled, sort, emptyMap(), Locale.ENGLISH, smart
    )

    @Test fun exactPrefixAndSubstringOutrankPackageAndKeepSelectedTieSort() {
        val exact = app("exact", "Mail")
        val prefixA = app("a", "Mail Alpha")
        val prefixZ = app("z", "Mail Zeta")
        val contains = app("other", "Webmail")
        val packageOnly = app("mail", "Contacts")
        val catalog = listOf(packageOnly, contains, prefixA, exact, prefixZ)
        assertEquals(listOf(exact, prefixZ, prefixA, contains, packageOnly),
            projectDrawerApps(request(catalog, "mail", sort = AppSort.Z_A)))
    }

    @Test fun transliterationInitialsAndBothKeyboardLayoutsFindRealApps() {
        val telegram = app("tg", "Телеграм")
        val youtube = app("yt", "YouTube")
        val maps = app("maps", "Google Maps")
        val cafe = app("cafe", "Café")
        val catalog = listOf(telegram, youtube, maps, cafe)
        assertEquals(listOf(telegram), projectDrawerApps(request(catalog, "telegram")))
        assertEquals(listOf(telegram), projectDrawerApps(request(catalog, "ntktuhfv")))
        assertEquals(listOf(youtube), projectDrawerApps(request(catalog, "нщгегиу")))
        assertEquals(listOf(maps), projectDrawerApps(request(catalog, "gm")))
        assertEquals(listOf(cafe), projectDrawerApps(request(catalog, "cafe")))
        assertEquals(listOf(maps), projectDrawerApps(request(catalog, "goo map")))
    }

    @Test fun cyrillicShortIStaysDistinctAndCanonicalFormsMatch() {
        val short = app("short", "Май")
        val ordinary = app("ordinary", "Маи")
        val catalog = listOf(ordinary, short)
        assertEquals(listOf(RankedAppMatch(short, 0)), smartAppMatches(catalog, "май"))
        assertEquals(listOf(RankedAppMatch(ordinary, 0)), smartAppMatches(catalog, "маи"))
        assertEquals(listOf(RankedAppMatch(short, 0)), smartAppMatches(catalog, "маи\u0306"))
        assertEquals(listOf(short), projectDrawerApps(request(catalog, "may")))
        val cafe = app("cafe", "Café")
        val tree = app("tree", "Ёлка")
        assertEquals(listOf(cafe), projectDrawerApps(request(listOf(cafe), "cafe")))
        assertEquals(listOf(tree), projectDrawerApps(request(listOf(tree), "елка")))
    }

    @Test fun hiddenAppsDisabledSearchAndLegacyModeRemainAuthoritative() {
        val telegram = app("tg", "Телеграм")
        val catalog = listOf(telegram)
        assertEquals(emptyList<LaunchableApp>(), projectDrawerApps(request(catalog, "telegram",
            hidden = setOf(telegram.id))))
        assertEquals(emptyList<LaunchableApp>(), projectDrawerApps(request(catalog, "telegram",
            smart = false)))
        assertEquals(catalog, projectDrawerApps(request(catalog, "unrelated", enabled = false)))
        assertEquals(catalog, projectDrawerApps(request(catalog, "")))
    }

    @Test fun aliasNeverAutoLaunchesAndExistingUniqueLiteralStillCan() {
        val telegram = app("tg", "Телеграм")
        assertNull(singleDrawerImeMatch("telegram", "telegram", true, listOf(telegram)))
        assertEquals(telegram, singleDrawerImeMatch("Телег", "Телег", true, listOf(telegram)))
        assertNull(singleDrawerImeMatch("Телег", "Тел", true, listOf(telegram)))
    }

    @Test fun preparedSearchReusesCatalogAcrossQueriesAndRejectsRenamedOrRemovedApps() {
        val tg = app("tg", "Телеграм")
        val maps = app("maps", "Google Maps")
        val apps = listOf(tg, maps)
        val cache = SmartAppIndexCache()
        val index = cache.forCatalog(apps)
        assertSame(index, cache.forCatalog(apps.toList()))
        assertEquals(listOf(tg), projectDrawerApps(request(apps, "telegram"), cache))
        assertEquals(listOf(maps), projectDrawerApps(request(apps, "gm"), cache))
        assertSame(index, cache.forCatalog(apps))
        assertEquals(emptyList<LaunchableApp>(), projectDrawerApps(
            request(apps, "telegram", hidden = setOf(tg.id)), cache))
        val renamed = tg.copy(label = "Messages")
        val changed = listOf(renamed)
        assertNotSame(index, cache.forCatalog(changed))
        assertEquals(emptyList<LaunchableApp>(), projectDrawerApps(request(changed, "telegram"), cache))
        assertEquals(listOf(renamed), projectDrawerApps(request(changed, "messages"), cache))
        assertEquals(emptyList<LaunchableApp>(), projectDrawerApps(request(emptyList(), "messages"), cache))
    }

    @Test fun preparedSearchPreservesQueryAndSortResults() {
        val apps = listOf(app("a", "Café"), app("b", "Google Maps"), app("c", "Телеграм"),
            app("d", "Mail"), app("e", "Webmail"), app("f", "YouTube"))
        val cache = SmartAppIndexCache()
        for (sort in AppSort.entries) for (query in listOf("", "cafe", "gm", "ntktuhfv",
            "нщгегиу", "mail", "goo map", "not installed")) {
            val input = request(apps, query, sort = sort)
            assertEquals(projectDrawerApps(input), projectDrawerApps(input, cache))
        }
    }

    @Test fun adaptiveOrbitBlendsRanksPreservesPinsAndNeverExposesHiddenApps() {
        val frequent = app("frequent")
        val recent = app("recent")
        val pinned = app("pinned")
        val hidden = app("hidden")
        val fresh = app("fresh")
        val apps = listOf(frequent, recent, pinned, hidden, fresh)
        val stats = mapOf(frequent.id to LaunchStats(50, 1),
            recent.id to LaunchStats(3, 10), hidden.id to LaunchStats(1000, 1000))
        assertEquals(listOf(pinned, frequent, recent), chooseReferenceApps(apps, setOf(hidden.id),
            stats, 3, listOf(pinned.id)))
        assertEquals(listOf(pinned, recent, frequent), chooseReferenceApps(apps, setOf(hidden.id),
            stats, 3, listOf(pinned.id), adaptive = true))
        assertEquals(listOf(pinned), chooseReferenceApps(apps, setOf(hidden.id), stats, 1,
            listOf(pinned.id), adaptive = true))
        val fallback = chooseReferenceApps(apps, setOf(hidden.id), emptyMap(), 4, listOf(pinned.id))
        assertEquals(fallback, chooseReferenceApps(apps, setOf(hidden.id), emptyMap(), 4,
            listOf(pinned.id), adaptive = true))
    }

    @Test fun adaptiveRanksAreDeterministicAndBoundedWithLargeCatalog() {
        val apps = (1..200).map { app("app$it") }
        val stats = apps.mapIndexed { index, app ->
            app.id to LaunchStats((index + 1).toLong(), (201 - index).toLong())
        }.toMap()
        val first = adaptiveOrbitApps(apps, stats, 15)
        assertEquals(15, first.size)
        assertEquals(15, first.distinctBy { it.id }.size)
        assertEquals(first, adaptiveOrbitApps(apps.reversed(), stats, 15))
        assertEquals(emptyList<LaunchableApp>(), adaptiveOrbitApps(apps, stats, 0))
    }
}
