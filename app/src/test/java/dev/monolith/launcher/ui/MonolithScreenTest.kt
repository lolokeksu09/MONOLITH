package dev.monolith.launcher.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performScrollTo
import dev.monolith.launcher.data.AppIconStyle
import dev.monolith.launcher.data.LauncherMotion
import dev.monolith.launcher.data.AppTaskShortcut
import dev.monolith.launcher.data.LaunchableApp
import dev.monolith.launcher.data.LaunchStats
import dev.monolith.launcher.data.LaunchEvent
import dev.monolith.launcher.data.LauncherPreferences
import dev.monolith.launcher.data.DrawerSearchPosition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Compose-level checks for the HOME / drawer / settings paths. These run as local
 * unit tests under Robolectric with native graphics, so they execute in CI without
 * an emulator. They are not a substitute for physical TalkBack or motion review.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class MonolithScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val appAlpha = LaunchableApp("pkg/alpha", "Alpha", "pkg", "alpha")
    private val appBeta = LaunchableApp("pkg/beta", "Beta", "pkg", "beta")
    private val appGamma = LaunchableApp("pkg/gamma", "Gamma", "pkg", "gamma")
    private val currentPreferences = mutableStateOf(LauncherPreferences())
    private val currentFavorites = mutableStateOf<List<String>>(emptyList())
    private val homeRequest = mutableStateOf(0)

    private fun launchMonolith(
        apps: List<LaunchableApp> = listOf(appAlpha, appBeta),
        loading: Boolean = false,
        loadError: Boolean = false,
        hiddenApps: Set<String> = emptySet(),
        launchStats: Map<String, LaunchStats> = emptyMap(),
        onRetry: () -> Unit = {},
        onPreferencesChange: (LauncherPreferences) -> Unit =
            { currentPreferences.value = it },
        onClearLaunchHistory: () -> Unit = {},
        onLaunch: (LaunchableApp) -> Unit = {},
        isDefaultHome: Boolean = true,
        loadAppShortcuts: suspend (LaunchableApp) -> List<AppTaskShortcut> = { emptyList() },
        onLaunchShortcut: (LaunchableApp, AppTaskShortcut) -> Unit = { _, _ -> },
        appsProvider: () -> List<LaunchableApp> = { apps },
        hiddenAppsProvider: () -> Set<String> = { hiddenApps },
        intelligenceEvents: List<LaunchEvent> = emptyList(),
        launchStatsProvider: () -> Map<String, LaunchStats> = { launchStats },
        onSearchLaunch: (LaunchableApp) -> Unit = onLaunch
    ) {
        composeRule.setContent {
            MonolithScreen(
                apps = appsProvider(),
                preferences = currentPreferences.value,
                homeRequestGeneration = homeRequest.value,
                launchStats = launchStatsProvider(),
                hiddenApps = hiddenAppsProvider(),
                orbitFavorites = currentFavorites.value,
                loading = loading,
                loadError = loadError,
                isDefaultHome = isDefaultHome,
                onRetry = onRetry,
                onMakeDefaultHome = {},
                onLaunch = onLaunch,
                onAppInfo = {},
                onOrbitFavoritesChange = { currentFavorites.value = it },
                onPreferencesChange = onPreferencesChange,
                onHideApp = {},
                onUnhideApp = {},
                onClearLaunchHistory = onClearLaunchHistory,
                loadAppShortcuts = loadAppShortcuts,
                onLaunchShortcut = onLaunchShortcut,
                intelligenceEvents = intelligenceEvents,
                onSearchLaunch = onSearchLaunch
            )
        }
    }

    @Test
    fun regularPhoneLayoutPreservesApprovedHomeHierarchy() {
        val layout = referencePhoneLayout(412f, 860f, 1f)
        assertFalse(layout.compact)
        assertEquals(32, layout.mediaTopDp)
        assertEquals(142, layout.clockTopDp)
        assertEquals(78f, layout.clockFontSp)
        assertEquals(215, layout.quickAppsBottomDp)
        assertTrue(layout.showQuickApps)
        assertEquals(8, layout.editorialAppLimit)
        assertEquals(144, layout.editorialBottomDp)
    }

    @Test
    fun compactAndLargeFontLayoutsKeepTheClockAndReduceClutter() {
        val compact = referencePhoneLayout(320f, 640f, 1.5f)
        assertTrue(compact.compact)
        assertTrue(compact.showQuickApps)
        assertTrue(compact.clockFontSp < 78f)
        assertEquals(4, compact.editorialAppLimit)
        assertTrue(compact.editorialDayFontSp < 96f)

        val short = referencePhoneLayout(320f, 520f, 2f)
        assertTrue(short.compact)
        assertFalse(short.showQuickApps)
        assertFalse(short.showClockDate)
        assertFalse(short.showEditorialGreeting)
        assertTrue(short.clockFontSp > 0f)
        assertTrue(short.clockTopDp + short.clockLineSp * 2f < 260f)

        // An invalid font scale cannot create NaN offsets or font sizes.
        assertTrue(referencePhoneLayout(320f, 520f, Float.NaN).clockFontSp.isFinite())
    }

    @Test
    fun veryShortScreenRetainsOrbitAndAppsNavigationWithoutQuickDockOverlap() {
        composeRule.setContent {
            Box(Modifier.size(320.dp, 520.dp)) {
                ReferenceHome(
                    apps = listOf(appAlpha, appBeta),
                    iconStyle = AppIconStyle.ORIGINAL,
                    homeRequestGeneration = 0,
                    isDefaultHome = true,
                    loading = false,
                    loadError = false,
                    onRetry = {},
                    onLaunch = {},
                    onAppActions = {},
                    onAllApps = {},
                    onSettings = {},
                    onMakeDefaultHome = {}
                )
            }
        }
        composeRule.onNodeWithText("OPEN ORBIT").assertExists()
        composeRule.onNodeWithText("QUICK ACCESS").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Settings").assertExists()
    }

    @Test
    fun precisionHomeShowsTimepieceAndSmallOrbitHitTarget() {
        launchMonolith(apps = listOf(appAlpha, appBeta))
        composeRule.onNodeWithText("MONOLITH").assertExists()
        // Quick access is omitted on genuinely short HOME layouts.
        // The central Orbit trigger must remain accessible.
        composeRule.onNodeWithText("OPEN ORBIT").assertExists()
        composeRule.onNodeWithText("System playback controls").assertDoesNotExist()
        // On short layouts the collapsed quick-access panel is intentionally hidden.
        // The real app shortcut must still be accessible once Orbit expands.
        val center = composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications collapsed"
            )
        )
        val width = center.fetchSemanticsNode().boundsInRoot.width
        val settingsWidth = composeRule.onNodeWithContentDescription("Settings")
            .fetchSemanticsNode().boundsInRoot.width
        assertTrue("The optical dial must not expand the 48dp tap target",
            width <= settingsWidth * 1.5f)
        center.performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Alpha").assertExists()
        composeRule.onNodeWithText("MONOLITH").assertDoesNotExist()
        composeRule.onNodeWithText("QUICK ACCESS").assertDoesNotExist()
    }

    @Test
    fun orbitTriggerOnlyOccupiesCentralTouchTarget() {
        launchMonolith(apps = listOf(appAlpha))
        val collapsed = composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications collapsed"
            )
        )
        val triggerWidth = collapsed.fetchSemanticsNode().boundsInRoot.width
        val settingsWidth = composeRule.onNodeWithContentDescription("Settings")
            .fetchSemanticsNode().boundsInRoot.width
        assertTrue("Orbit must not turn its whole 304dp area into a button",
            triggerWidth <= settingsWidth * 1.5f)
        collapsed.performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Alpha").assertExists()
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications expanded"
            )
        ).assertExists()
    }

    @Test
    fun visibleOrbitTriggerKeepsSmallTouchAreaAndButtonSemantics() {
        launchMonolith(apps = listOf(appAlpha, appBeta))
        val center = composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications collapsed"
            ) and SemanticsMatcher.expectValue(
                SemanticsProperties.Role, Role.Button
            )
        )
        center.assertExists()
        val width = center.fetchSemanticsNode().boundsInRoot.width
        val settingsWidth = composeRule.onNodeWithContentDescription("Settings")
            .fetchSemanticsNode().boundsInRoot.width
        assertTrue("The stronger visible ring must preserve the 48dp touch boundary",
            width <= settingsWidth * 1.5f)
        center.performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("OPEN ORBIT").assertDoesNotExist()
    }

    @Test
    fun expandedOrbitCollapseIsAnAccessibleButton() {
        launchMonolith(apps = listOf(appAlpha, appBeta))
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications collapsed"
            )
        ).performClick()
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications expanded"
            ) and SemanticsMatcher.expectValue(
                SemanticsProperties.Role, Role.Button
            )
        ).performClick()
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNode(
                    SemanticsMatcher.expectValue(
                        SemanticsProperties.StateDescription, "Orbit applications collapsed"
                    )
                ).assertExists()
            }.isSuccess
        }
    }

    @Test
    fun collapseControlStillClosesOrbitOnOrdinaryTap() {
        launchMonolith(apps = listOf(appAlpha, appBeta))
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications collapsed"
            )
        ).performClick()
        composeRule.onNodeWithText("Collapse orbit").performClick()
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNode(
                    SemanticsMatcher.expectValue(
                        SemanticsProperties.StateDescription, "Orbit applications collapsed"
                    )
                ).assertExists()
            }.isSuccess
        }
    }

    @Test
    fun orbitCollapseControlIsDisabledDuringExitAnimation() {
        val expanded = mutableStateOf(true)
        composeRule.setContent {
            MinimalScene(
                now = java.time.LocalDateTime.of(2026, 11, 30, 12, 0),
                apps = listOf(appAlpha),
                iconStyle = AppIconStyle.ORIGINAL,
                orbitOpen = expanded.value,
                motionDuration = 420,
                onOpenOrbit = { expanded.value = true },
                onCloseOrbit = { expanded.value = false },
                onLaunch = {},
                onActions = {},
                onPlayPause = {},
                onNext = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Collapse orbit").assertExists()
        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.runOnIdle {
                expanded.value = false
                // Publish the snapshot before advancing the paused frame clock.
                Snapshot.sendApplyNotifications()
            }
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.onNodeWithText("Collapse orbit").assertExists()
            // The outgoing row is still composed, but must not reopen Orbit.
            composeRule.onNodeWithText("Collapse orbit").assertIsNotEnabled()
            assertFalse(expanded.value)
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Collapse orbit").assertDoesNotExist()
    }

    @Test
    fun orbitWithoutMotionPreservesLaunchAndCollapseControls() {
        val expanded = mutableStateOf(false)
        val launched = mutableListOf<LaunchableApp>()
        composeRule.setContent {
            Box(Modifier.size(320.dp, 520.dp)) {
                MinimalScene(
                    now = java.time.LocalDateTime.of(2026, 11, 30, 12, 0),
                    apps = listOf(appAlpha),
                    iconStyle = AppIconStyle.ORIGINAL,
                    orbitOpen = expanded.value,
                    motionDuration = 0,
                    onOpenOrbit = { expanded.value = true },
                    onCloseOrbit = { expanded.value = false },
                    onLaunch = { launched += it },
                    onActions = {},
                    onPlayPause = {},
                    onNext = {}
                )
            }
        }
        val center = SemanticsMatcher.expectValue(
            SemanticsProperties.StateDescription, "Orbit applications collapsed"
        )
        composeRule.onNode(center).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Alpha").performClick()
        assertEquals(listOf(appAlpha), launched)
        composeRule.onNodeWithText("Collapse orbit").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Collapse orbit").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Alpha").assertDoesNotExist()
        composeRule.onNode(center).assertExists()
    }

    @Test
    fun reorderedOrbitSlotsLaunchCurrentAppAndRetainControlSemantics() {
        val orbitApps = mutableStateOf(listOf(appAlpha, appBeta))
        val expanded = mutableStateOf(true)
        val launched = mutableListOf<LaunchableApp>()
        composeRule.setContent {
            Box(Modifier.size(320.dp, 520.dp)) {
                MinimalScene(
                    now = java.time.LocalDateTime.of(2026, 12, 1, 12, 0),
                    apps = orbitApps.value, iconStyle = AppIconStyle.ORIGINAL,
                    orbitOpen = expanded.value, motionDuration = 0,
                    onOpenOrbit = { expanded.value = true },
                    onCloseOrbit = { expanded.value = false },
                    onLaunch = { launched += it }, onActions = {},
                    onPlayPause = {}, onNext = {}
                )
            }
        }
        composeRule.onNodeWithContentDescription("Alpha").performClick()
        composeRule.runOnIdle { orbitApps.value = listOf(appBeta, appAlpha) }
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Beta").performClick()
        assertEquals(listOf(appAlpha, appBeta), launched)
        composeRule.onNodeWithText("Collapse orbit").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Beta").assertDoesNotExist()
        composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription,
                "Orbit applications collapsed")
        ).assertExists()
    }

    @Test
    fun longPressDragFromCollapseLaunchesSingleOrbitApp() {
        val launched = mutableListOf<LaunchableApp>()
        launchMonolith(apps = listOf(appAlpha), onLaunch = { launched += it })
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications collapsed"
            )
        ).performClick()
        composeRule.waitForIdle()
        // The existing Collapse control is 176dp below the Orbit center.
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications expanded"
            )
        ).performTouchInput {
            val start = center
            val pxPerDp = height / 48f
            down(start)
            advanceEventTime(800L)
            moveTo(Offset(start.x, start.y - 48f * pxPerDp))
            moveTo(Offset(start.x, start.y - 176f * pxPerDp))
            up()
        }
        composeRule.waitForIdle()
        assertEquals(listOf(appAlpha), launched)
        // Quick access is omitted on genuinely short HOME layouts.
        // Navigation and the central Orbit trigger must remain usable.
        composeRule.onNodeWithText("OPEN ORBIT").assertExists()
    }

    @Test
    fun dragReleaseBetweenCollapseAndOrbitIconDoesNotLaunch() {
        val launched = mutableListOf<LaunchableApp>()
        launchMonolith(apps = listOf(appAlpha), onLaunch = { launched += it })
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications collapsed"
            )
        ).performClick()
        composeRule.waitForIdle()
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications expanded"
            )
        ).performTouchInput {
            val start = center
            val pxPerDp = height / 48f
            down(start)
            advanceEventTime(800L)
            moveTo(Offset(start.x, start.y - 48f * pxPerDp))
            moveTo(Offset(start.x, start.y - 88f * pxPerDp))
            up()
        }
        composeRule.waitForIdle()
        assertTrue(launched.isEmpty())
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications expanded"
            )
        ).assertExists()
    }

    @Test
    fun oneHandedBottomSearchIsOptInAndStillFilters() {
        launchMonolith()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Search bar position").assertExists()
        composeRule.onNodeWithText("Bottom").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(DrawerSearchPosition.BOTTOM,
            currentPreferences.value.drawerSearchPosition)
        composeRule.onNodeWithText("Back home").performScrollTo().performClick()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        // Partial query avoids matching both TextField value and result label.
        composeRule.onNode(hasSetTextAction()).performTextInput("Bet")
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNodeWithText("Alpha").assertDoesNotExist()
                composeRule.onNodeWithText("Beta").assertExists()
            }.isSuccess
        }
        composeRule.onNodeWithText("Beta").assertIsDisplayed()
    }

    @Test
    fun backReturnsToParentSettingsAndThenDrawerOrigin() {
        assertEquals(Screen.SETTINGS, destinationOnBack(Screen.ORBIT_APPS, Screen.HOME))
        assertEquals(Screen.SETTINGS, destinationOnBack(Screen.HIDDEN_APPS, Screen.ALL_APPS))
        assertEquals(Screen.ALL_APPS, destinationOnBack(Screen.SETTINGS, Screen.ALL_APPS))
        assertEquals(Screen.HOME, destinationOnBack(Screen.SETTINGS, Screen.HOME))
        assertEquals(Screen.HOME, destinationOnBack(Screen.ALL_APPS, Screen.HOME))
    }

    @Test
    fun editorialRecentShortcutsOpenActualAppsWithoutChangingOrbitFavorites() {
        val launched = mutableListOf<LaunchableApp>()
        currentFavorites.value = listOf(appAlpha.id)
        launchMonolith(
            apps = listOf(appAlpha, appBeta),
            launchStats = mapOf(appBeta.id to LaunchStats(1, 100L)),
            onLaunch = { launched += it }
        )
        composeRule.onNodeWithText("EDITORIAL →").performClick()
        composeRule.onNodeWithText("RECENT IN MONOLITH").assertExists()
        composeRule.onNodeWithContentDescription("Beta").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(appBeta), launched)
        assertEquals(listOf(appAlpha.id), currentFavorites.value)
        composeRule.onNodeWithText("OPEN ORBIT").assertExists()
    }

    @Test
    fun editorialFreshOrHiddenHistoryUsesRealQuickAccessFallback() {
        launchMonolith(
            apps = listOf(appAlpha, appBeta),
            hiddenApps = setOf(appBeta.id),
            launchStats = mapOf(appBeta.id to LaunchStats(1, 100L))
        )
        composeRule.onNodeWithText("EDITORIAL →").performClick()
        composeRule.onNodeWithText("QUICK ACCESS").assertExists()
        composeRule.onNodeWithText("RECENT IN MONOLITH").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Alpha").assertExists()
        composeRule.onNodeWithContentDescription("Beta").assertDoesNotExist()
    }

    @Test
    fun emptyEditorialOffersRealPathToAllApps() {
        launchMonolith(apps = emptyList())
        composeRule.onNodeWithText("EDITORIAL →").performClick()
        composeRule.onNodeWithText("Browse all apps").performClick()
        composeRule.onNodeWithText("Apps").assertIsDisplayed()
    }

    @Test
    fun emptyCatalogShowsLoading() {
        launchMonolith(apps = emptyList(), loading = true)
        composeRule.onNodeWithText("Loading applications…").assertIsDisplayed()
    }

    @Test
    fun catalogErrorOffersRetry() {
        var retried = false
        launchMonolith(apps = emptyList(), loadError = true, onRetry = { retried = true })
        composeRule.onNodeWithText("Unable to load apps. Try again").performClick()
        composeRule.waitForIdle()
        assertTrue(retried)
        composeRule.onNodeWithText(
            "App list could not refresh. Using the last loaded list. Tap to retry."
        ).assertDoesNotExist()
    }

    @Test
    fun firstLoadFailureInDrawerOffersExactlyOneRetry() {
        var retries = 0
        launchMonolith(apps = emptyList(), loadError = true, onRetry = { retries++ })
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Unable to load installed applications").assertExists()
        composeRule.onAllNodesWithText("Try again").assertCountEquals(1)
        composeRule.onNodeWithText(
            "App list could not refresh. Using the last loaded list. Tap to retry."
        ).assertDoesNotExist()
        composeRule.onNodeWithText("Try again").performClick()
        assertEquals(1, retries)
    }

    @Test
    fun failedRefreshWithExistingCatalogKeepsAppsVisible() {
        launchMonolith(apps = listOf(appAlpha), loadError = true)
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Alpha").assertExists()
        composeRule.onNodeWithText(
            "App list could not refresh. Using the last loaded list. Tap to retry."
        ).assertExists()
        composeRule.onNodeWithText("Unable to load installed applications")
            .assertDoesNotExist()
    }

    @Test
    fun sortMenuAnnouncesTheActiveChoice() {
        launchMonolith()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("A–Z").performClick()
        composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)
                and hasText("A–Z")
        ).assertExists()
    }

    @Test
    fun tappingEmptyBackgroundClosesExpandedOrbit() {
        launchMonolith()
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Orbit applications collapsed"
            )
        ).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Dismiss expanded orbit").performClick()
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNode(
                    SemanticsMatcher.expectValue(
                        SemanticsProperties.StateDescription, "Orbit applications collapsed"
                    )
                ).assertExists()
            }.isSuccess
        }
    }

    @Test
    fun noSearchResultsHaveAccessibleClearAction() {
        launchMonolith()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("unlikely-zz9")
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNodeWithText("No applications found").assertExists()
            }.isSuccess
        }
        composeRule.onNodeWithText("Clear search").performClick()
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNodeWithText("Alpha").assertExists()
                composeRule.onNodeWithText("Beta").assertExists()
            }.isSuccess
        }
    }

    @Test
    fun compactDrawerHeaderRetainsAccessibleSearchAndBackNavigation() {
        launchMonolith()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Apps").assertIsDisplayed()
        // Drawer no longer stacks the redundant brand subtitle above its title.
        composeRule.onNodeWithText("MONOLITH").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Search applications").assertExists()
        composeRule.onNode(hasSetTextAction()).performTextInput("Bet")
        composeRule.waitUntil(5_000) {
            runCatching { composeRule.onNodeWithText("Beta").assertIsDisplayed() }.isSuccess
        }
        composeRule.onNodeWithContentDescription("Back home").performClick()
        composeRule.onNodeWithText("OPEN ORBIT").assertExists()
    }

    @Test
    fun compactDrawerHeaderPreservesBottomSearchPosition() {
        currentPreferences.value = LauncherPreferences(
            drawerSearchPosition = DrawerSearchPosition.BOTTOM
        )
        launchMonolith()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Apps").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Search applications").assertExists()
        composeRule.onNode(hasSetTextAction()).performTextInput("Bet")
        composeRule.waitUntil(5_000) {
            runCatching { composeRule.onNodeWithText("Beta").assertIsDisplayed() }.isSuccess
        }
    }

    @Test
    fun drawerListsInstalledApps() {
        launchMonolith()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Alpha").assertIsDisplayed()
        composeRule.onNodeWithText("Beta").assertIsDisplayed()
    }

    @Test
    fun appTaskShortcutLaunchesSelectedAppActionAndReturnsHome() {
        val task = AppTaskShortcut("compose", "Compose message")
        val launched = mutableListOf<Pair<LaunchableApp, AppTaskShortcut>>()
        launchMonolith(
            loadAppShortcuts = { app -> if (app == appAlpha) listOf(task) else emptyList() },
            onLaunchShortcut = { app, shortcut -> launched += app to shortcut }
        )
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Alpha").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Compose message").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(appAlpha to task), launched)
        composeRule.onNodeWithText("ALL APPS ↑").assertExists()
        composeRule.onNodeWithText("Compose message").assertDoesNotExist()
    }

    @Test
    fun actionSheetClosesWhenSelectedAppDisappearsOrIsHidden() {
        val installed = mutableStateOf(listOf(appAlpha, appBeta))
        val hidden = mutableStateOf(emptySet<String>())
        launchMonolith(appsProvider = { installed.value }, hiddenAppsProvider = { hidden.value },
            loadAppShortcuts = { listOf(AppTaskShortcut("compose", "Compose message")) })
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Alpha").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Pin to Orbit").assertExists()
        composeRule.runOnIdle { installed.value = listOf(appBeta) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Pin to Orbit").assertDoesNotExist()
        composeRule.onNodeWithText("Compose message").assertDoesNotExist()
        composeRule.onNodeWithText("Beta").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Pin to Orbit").assertExists()
        composeRule.runOnIdle { hidden.value = setOf(appBeta.id) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Pin to Orbit").assertDoesNotExist()
        composeRule.onNodeWithText("Compose message").assertDoesNotExist()
        composeRule.onNodeWithText("Beta").assertDoesNotExist()
    }

    @Test
    fun learnedShortcutIsOfferedOnlyWithIntelligenceEnabled() {
        val actions = (1..5).map { AppTaskShortcut("s$it", "Action $it") }
        val now = System.currentTimeMillis()
        val events = listOf(LaunchEvent(appAlpha.id, now - 1000, 1, "s5"),
            LaunchEvent(appAlpha.id, now - 2000, 1, "s5"))
        val launched = mutableListOf<AppTaskShortcut>()
        currentPreferences.value = LauncherPreferences(launchIntelligence = true)
        launchMonolith(intelligenceEvents = events, loadAppShortcuts = { actions },
            onLaunchShortcut = { _, action -> launched += action })
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Alpha").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Recommended from local usage").assertExists()
        composeRule.onNodeWithText("Action 5").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(actions.last()), launched)
        composeRule.runOnIdle { currentPreferences.value = LauncherPreferences() }
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Alpha").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Action 5").assertDoesNotExist()
        composeRule.onNodeWithText("Recommended from local usage").assertDoesNotExist()
        composeRule.onNodeWithText("Action 1").assertExists()
    }

    @Test
    fun openActionSheetReloadsAfterSamePackageInvalidation() {
        val published = mutableStateOf(listOf(AppTaskShortcut("old", "Old action")))
        launchMonolith(loadAppShortcuts = { published.value })
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Alpha").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Old action").assertExists()
        composeRule.runOnIdle {
            published.value = listOf(AppTaskShortcut("new", "New action"))
            AppIconCache.invalidate(appAlpha.packageName)
        }
        composeRule.waitUntil(5_000) {
            runCatching { composeRule.onNodeWithText("New action").assertExists() }.isSuccess
        }
        composeRule.onNodeWithText("Old action").assertDoesNotExist()
    }

    @Test
    fun nonDefaultHomeKeepsExistingActionsWithoutQueryingTaskShortcuts() {
        var queried = false
        launchMonolith(isDefaultHome = false, loadAppShortcuts = {
            queried = true
            listOf(AppTaskShortcut("compose", "Compose message"))
        })
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Alpha").performTouchInput { longClick() }
        composeRule.waitForIdle()
        assertFalse(queried)
        composeRule.onNodeWithText("Compose message").assertDoesNotExist()
        composeRule.onNodeWithText("Pin to Orbit").assertExists()
    }

    @Test
    fun longPressAppCanPinAndUnpinWithoutOpeningSettings() {
        launchMonolith()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Alpha").performTouchInput { longClick() }
        composeRule.onNodeWithText("Pin to Orbit").performClick()
        composeRule.waitForIdle()

        assertEquals(listOf(appAlpha.id), currentFavorites.value)
        composeRule.onNodeWithText("Remove from Orbit").performClick()
        composeRule.waitForIdle()
        assertTrue(currentFavorites.value.isEmpty())
        composeRule.onNodeWithText("Pin to Orbit").assertExists()
    }

    @Test
    fun orbitCustomizerFiltersPinnedAppsWithoutChangingSavedOrder() {
        currentFavorites.value = listOf(appBeta.id)
        launchMonolith()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Customize orbit apps").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Alpha").assertExists()
        composeRule.onNodeWithText("Beta").assertExists()

        composeRule.onNodeWithText("Pinned only").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Beta").assertExists()
        composeRule.onNodeWithText("Alpha").assertDoesNotExist()
        composeRule.onNodeWithText("All applications").performClick()
        composeRule.onNodeWithText("Alpha").assertExists()
        assertEquals(listOf(appBeta.id), currentFavorites.value)
    }

    @Test
    fun fullOrbitDoesNotAllowSilentExtraPin() {
        currentFavorites.value = (1..15).map { "pkg/app-$it" }
        launchMonolith()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Alpha").performTouchInput { longClick() }

        composeRule.onNodeWithText("Pin to Orbit").assertIsNotEnabled()
        composeRule.onNodeWithText("Orbit is full (15/15). Remove a pin first.").assertExists()
        assertEquals(15, currentFavorites.value.size)
    }

    @Test
    fun hiddenAppsNeverAppearInDrawer() {
        launchMonolith(hiddenApps = setOf(appAlpha.id))
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Alpha").assertDoesNotExist()
        composeRule.onNodeWithText("Beta").assertIsDisplayed()
    }

    @Test
    fun changingQueryHidesEarlierCatalogWhileDebouncing() {
        assertTrue(drawerQueryIsSettling("Bet", "Al", searchEnabled = true))
        assertTrue(drawerQueryIsSettling("", "Al", searchEnabled = true))
        assertFalse(drawerQueryIsSettling("Bet", "Bet", searchEnabled = true))
        assertFalse(drawerQueryIsSettling("Bet", "Al", searchEnabled = false))

        launchMonolith()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("Bet")
        composeRule.onNodeWithText("Alpha").assertDoesNotExist()
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNodeWithText("Beta").assertExists()
            }.isSuccess
        }
    }

    @Test
    fun searchImeLaunchesSingleSettledResultAndReturnsHome() {
        val launched = mutableListOf<LaunchableApp>()
        assertEquals(appBeta, singleDrawerImeMatch("Bet", "Bet", true, listOf(appBeta)))
        launchMonolith(onLaunch = { launched += it })
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("Bet")
        composeRule.waitUntil(5_000) {
            runCatching { composeRule.onNodeWithText("Beta").assertIsDisplayed() }.isSuccess
        }
        composeRule.onNode(hasSetTextAction()).performImeAction()
        composeRule.waitForIdle()
        assertEquals(listOf(appBeta), launched)
        // Quick access is omitted on genuinely short HOME layouts.
        // Navigation and the central Orbit trigger must remain usable.
        composeRule.onNodeWithText("OPEN ORBIT").assertExists()
    }

    @Test
    fun searchTileAndLiteralImeUseSearchProvenanceButUnfilteredTileDoesNot() {
        val ordinary = mutableListOf<LaunchableApp>()
        val search = mutableListOf<LaunchableApp>()
        currentPreferences.value = LauncherPreferences(smartDrawerSearch = true,
            launchIntelligence = true)
        launchMonolith(onLaunch = { ordinary += it }, onSearchLaunch = { search += it })
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Alpha").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("Bet")
        composeRule.waitUntil(5_000) {
            runCatching { composeRule.onNodeWithText("Beta").assertIsDisplayed() }.isSuccess
        }
        composeRule.onNodeWithText("Beta").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("Alp")
        composeRule.waitUntil(5_000) {
            runCatching { composeRule.onNodeWithText("Alpha").assertIsDisplayed() }.isSuccess
        }
        composeRule.onNode(hasSetTextAction()).performImeAction()
        composeRule.waitForIdle()
        assertEquals(listOf(appAlpha), ordinary)
        assertEquals(listOf(appBeta, appAlpha), search)
    }

    @Test
    fun searchImeNeverLaunchesStaleEmptyOrAmbiguousResults() {
        assertEquals(null, singleDrawerImeMatch("Be", "Al", true, listOf(appBeta)))
        assertEquals(null, singleDrawerImeMatch("", "", true, listOf(appBeta)))
        assertEquals(null, singleDrawerImeMatch("Be", "Be", false, listOf(appBeta)))
        assertEquals(null, singleDrawerImeMatch("a", "a", true, listOf(appAlpha, appBeta)))
        assertEquals(null, singleDrawerImeMatch("Be", "Be", true, null))

        val launched = mutableListOf<LaunchableApp>()
        launchMonolith(onLaunch = { launched += it })
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("a")
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNodeWithText("Alpha").assertIsDisplayed()
                composeRule.onNodeWithText("Beta").assertIsDisplayed()
            }.isSuccess
        }
        composeRule.onNode(hasSetTextAction()).performImeAction()
        composeRule.waitForIdle()
        assertTrue(launched.isEmpty())
        composeRule.onNodeWithText("Apps").assertIsDisplayed()
    }

    @Test
    fun drawerSearchFiltersAfterDebounce() {
        launchMonolith()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Alpha").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextInput("zzz")
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNodeWithText("No applications found").assertExists()
            }.isSuccess
        }
        composeRule.onNodeWithText("No applications found").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Clear search").performClick()
        // Synchronize the Compose effect with Robolectric; the production
        // blank-query path does not include the 180ms debounce delay.
        composeRule.waitUntil(5_000) {
            runCatching {
                composeRule.onNodeWithText("Alpha").assertExists()
            }.isSuccess
        }
        composeRule.onNodeWithText("Alpha").assertIsDisplayed()
        composeRule.onNodeWithText("Beta").assertIsDisplayed()
    }

    @Test
    fun clearingLaunchHistoryRequiresExplicitConfirmation() {
        var clearCount = 0
        launchMonolith(onClearLaunchHistory = { clearCount++ })
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Clear launch history").performScrollTo().performClick()
        composeRule.onNodeWithText("Clear launch history?").assertIsDisplayed()

        composeRule.onNodeWithText("Cancel").performClick()
        assertEquals(0, clearCount)
        composeRule.onNodeWithText("Clear launch history").performClick()
        composeRule.onNodeWithText("Clear history").performClick()
        composeRule.waitForIdle()
        assertEquals(1, clearCount)
        composeRule.onNodeWithText("Clear launch history?").assertDoesNotExist()
    }

    @Test
    fun systemHomeRequestDismissesHistoryConfirmationWithoutClearing() {
        var clearCount = 0
        launchMonolith(onClearLaunchHistory = { clearCount++ })
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Clear launch history").performScrollTo().performClick()
        composeRule.onNodeWithText("Clear launch history?").assertIsDisplayed()

        composeRule.runOnIdle { homeRequest.value++ }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Clear launch history?").assertDoesNotExist()
        composeRule.onNodeWithText("OPEN ORBIT").assertExists()
        assertEquals(0, clearCount)
    }

    @Test
    fun orbitManagerSeparatesPinnedAndOtherAppsAndAllowsAccessibleReorder() {
        currentFavorites.value = listOf(appAlpha.id, appBeta.id)
        launchMonolith(apps = listOf(appAlpha, appBeta, appGamma))
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Customize orbit apps").performScrollTo().performClick()

        composeRule.onNodeWithText("Pinned (2)").assertExists()
        composeRule.onNodeWithText("Available (1)").assertExists()
        composeRule.onNodeWithContentDescription("Move Beta up").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(appBeta.id, appAlpha.id), currentFavorites.value)
        composeRule.onNodeWithContentDescription("Move Beta up").assertIsNotEnabled()
    }

    @Test
    fun orbitManagerCanClearSearchAndRestorePinnedAndAvailableLists() {
        currentFavorites.value = listOf(appBeta.id)
        launchMonolith(apps = listOf(appAlpha, appBeta))
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Customize orbit apps").performScrollTo().performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("not-an-installed-app")

        composeRule.onNodeWithText("No applications found").assertExists()
        composeRule.onNodeWithContentDescription("Clear search").performClick()
        composeRule.onNodeWithText("Pinned (1)").assertExists()
        composeRule.onNodeWithText("Available (1)").assertExists()
        assertEquals(listOf(appBeta.id), currentFavorites.value)
    }

    @Test
    fun precisionSettingsHaveSectionsAndPreserveDrawerBackOrigin() {
        launchMonolith()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Appearance").assertExists()
        composeRule.onNodeWithText("Orbit").assertExists()
        composeRule.onNodeWithText("App drawer").assertExists()
        composeRule.onNodeWithText("Management").assertExists()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("Apps").assertIsDisplayed()
    }

    @Test
    fun settingsSearchSwitchRowTogglesFromItsLabelAndHidesDependentChoices() {
        launchMonolith()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Search bar position").assertExists()

        // The whole settings row is an accessible switch, not a tiny hit target.
        composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch) and
                hasText("Show search bar in app drawer")
        ).assertExists()
        composeRule.onNodeWithText("Show search bar in app drawer").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertFalse(currentPreferences.value.showDrawerSearch)
        composeRule.onNodeWithText("Search bar position").assertDoesNotExist()
        composeRule.onNodeWithText("Smart app search").assertDoesNotExist()

        composeRule.onNodeWithText("Show search bar in app drawer").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(currentPreferences.value.showDrawerSearch)
        composeRule.onNodeWithText("Search bar position").assertExists()
    }

    @Test
    fun interactionSettingsUpdateIndependentChoicesAndRetainIconMode() {
        currentPreferences.value = LauncherPreferences(appIconStyle = AppIconStyle.INK)
        launchMonolith()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Orbit haptic feedback").performScrollTo().performClick()
        composeRule.onNodeWithText("Focus search when opening app drawer").performScrollTo().performClick()
        composeRule.onNodeWithText("HOME swipe gestures").performScrollTo().performClick()
        composeRule.onNodeWithText("Swipe drawer header down to close").performScrollTo().performClick()
        composeRule.onNodeWithText("Fast").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(currentPreferences.value.orbitHaptics)
        assertTrue(currentPreferences.value.drawerAutoFocus)
        assertFalse(currentPreferences.value.homeSwipeGestures)
        assertFalse(currentPreferences.value.drawerSwipeDismiss)
        assertEquals(LauncherMotion.FAST, currentPreferences.value.motion)
        assertEquals(AppIconStyle.INK, currentPreferences.value.appIconStyle)
    }

    @Test
    fun drawerAutoFocusRequestsFocusForBottomSearchWithoutUserTap() {
        currentPreferences.value = LauncherPreferences(drawerAutoFocus = true,
            drawerSearchPosition = DrawerSearchPosition.BOTTOM)
        launchMonolith()
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(hasSetTextAction()).assertIsFocused()
    }

    @Test
    fun optionalDrawerNavigationReopensLastVisibleApp() {
        currentPreferences.value = LauncherPreferences(drawerQuickNavigation = true)
        val launched = mutableListOf<LaunchableApp>()
        launchMonolith(apps = listOf(appAlpha, appBeta, appGamma),
            hiddenApps = setOf(appGamma.id),
            launchStats = mapOf(appAlpha.id to LaunchStats(8L, 10L),
                appBeta.id to LaunchStats(1L, 20L), appGamma.id to LaunchStats(99L, 30L)),
            onLaunch = { launched += it })
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Navigate").performClick()
        composeRule.onNodeWithText("Reopen Beta").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(appBeta), launched)
        composeRule.onNodeWithText("ALL APPS ↑").assertExists()
    }

    @Test
    fun alphabeticalDrawerRetainsScrollAndUpdatesRecentNavigationOnStatsChange() {
        currentPreferences.value = LauncherPreferences(drawerQuickNavigation = true)
        val apps = (1..40).map {
            LaunchableApp("sample/$it", "Alpha $it", "sample", "$it")
        } + LaunchableApp("sample/z", "Zulu", "sample", "z")
        val stats = mutableStateOf(mapOf(apps.last().id to LaunchStats(1L, 10L)))
        launchMonolith(apps = apps, launchStatsProvider = { stats.value })
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Navigate").performClick()
        composeRule.onNodeWithText("Jump to Z").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Zulu").assertIsDisplayed()
        composeRule.runOnIdle {
            stats.value = stats.value + (apps.first().id to LaunchStats(1L, 20L))
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Zulu").assertIsDisplayed()
        composeRule.onNodeWithText("Navigate").performClick()
        composeRule.onNodeWithText("Reopen Alpha 1").assertExists()
        composeRule.onNodeWithText("Reopen Zulu").assertDoesNotExist()
    }

    @Test
    fun drawerNavigationJumpUsesCurrentGridAndIsHiddenWhileSearching() {
        currentPreferences.value = LauncherPreferences(drawerQuickNavigation = true)
        val apps = (1..40).map {
            LaunchableApp("sample/$it", "Alpha $it", "sample", "$it")
        } + LaunchableApp("sample/z", "Zulu", "sample", "z")
        launchMonolith(apps = apps)
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.onNodeWithText("Navigate").performClick()
        composeRule.onNodeWithText("Jump to Z").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Zulu").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextInput("Zulu")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Navigate").assertDoesNotExist()
    }

    @Test
    fun settingsFooterReturnsHomeWithoutExtraActionNavigation() {
        launchMonolith()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Back home").performScrollTo().performClick()
        composeRule.onNodeWithText("OPEN ORBIT").assertExists()
        assertTrue(currentPreferences.value.showDrawerSearch)
    }

    @Test
    fun settingsIconModeSelectionIsAnnouncedAndReported() {
        val received = mutableListOf<LauncherPreferences>()
        launchMonolith(onPreferencesChange = {
            received.add(it)
            currentPreferences.value = it
        })
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Application icon appearance").assertIsDisplayed()

        val ink = composeRule.onNodeWithText("INK")
        ink.assertExists()
        composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.Selected, false)
                and hasText("INK")
        ).assertExists()
        ink.performClick()
        composeRule.waitForIdle()
        composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)
                and hasText("INK")
        ).assertExists()
        assertEquals(AppIconStyle.INK, received.last().appIconStyle)
    }

    @Test
    fun denseDrawerKeepsFullLongAppNameForAccessibility() {
        val longName = "Interactive live wallpapers"
        currentPreferences.value = LauncherPreferences(drawerColumns = 5)
        launchMonolith(
            apps = listOf(LaunchableApp("pkg/long", longName, "pkg", "long"))
        )
        composeRule.onNodeWithText("ALL APPS ↑").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription(longName).assertExists()
    }

    @Test
    fun settingsChoicesExposeRadioSelectionSemantics() {
        launchMonolith()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
                and SemanticsMatcher.expectValue(SemanticsProperties.Selected, false)
                and hasText("INK")
        ).assertExists()
    }

    @Test
    fun pageIndicatorExposesLocalizedPositionState() {
        launchMonolith()
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription, "Screen 1 of 2"
            )
        ).assertIsDisplayed()
    }
}
