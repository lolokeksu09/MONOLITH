package dev.monolith.launcher.data

import dev.monolith.launcher.ui.singleDrawerImeMatch
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
