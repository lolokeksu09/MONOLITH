package dev.monolith.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeSwipeTrackerTest {
    private fun swipe(x: Float, y: Float, page: Int = 0, orbitOpen: Boolean = false): HomeSwipeAction {
        val tracker = HomeSwipeTracker()
        tracker.move(x, y)
        return tracker.finish(page, orbitOpen)
    }

    @Test fun deliberateSwipesPreserveExistingPageAndDrawerNavigation() {
        assertEquals(HomeSwipeAction.SHOW_EDITORIAL, swipe(-100f, 10f))
        assertEquals(HomeSwipeAction.SHOW_MINIMAL, swipe(100f, 0f, page = 1))
        assertEquals(HomeSwipeAction.OPEN_DRAWER, swipe(5f, -100f))
        assertEquals(HomeSwipeAction.OPEN_DRAWER, swipe(0f, -100f, orbitOpen = true))
    }

    @Test fun downwardGestureCollapsesOrbitOrReturnsEditorialToMinimal() {
        assertEquals(HomeSwipeAction.COLLAPSE_ORBIT, swipe(5f, 110f, orbitOpen = true))
        assertEquals(HomeSwipeAction.SHOW_MINIMAL, swipe(5f, 110f, page = 1))
        assertEquals(HomeSwipeAction.NONE, swipe(0f, 110f))
    }

    @Test fun shortAmbiguousAndBoundarySwipesDoNotNavigate() {
        assertEquals(HomeSwipeAction.NONE, swipe(60f, 0f, page = 1))
        assertEquals(HomeSwipeAction.NONE, swipe(0f, -74f))
        assertEquals(HomeSwipeAction.NONE, swipe(-100f, -100f))
        assertEquals(HomeSwipeAction.NONE, swipe(100f, 0f))
        assertEquals(HomeSwipeAction.NONE, swipe(-100f, 0f, page = 1))
    }

    @Test fun directionLockRejectsReversalAndCrossAxisTurn() {
        val tracker = HomeSwipeTracker()
        tracker.move(-40f, 0f)
        tracker.move(150f, 0f)
        assertEquals(HomeSwipeAction.NONE, tracker.finish(1, false))
        tracker.move(-40f, 0f)
        tracker.move(0f, -150f)
        assertEquals(HomeSwipeAction.NONE, tracker.finish(0, false))
    }

    @Test fun cancelledGestureCannotLeakIntoNextGesture() {
        val tracker = HomeSwipeTracker()
        tracker.move(-150f, 0f)
        tracker.reset()
        tracker.move(0f, -20f)
        assertEquals(HomeSwipeAction.NONE, tracker.finish(0, false))
        tracker.move(0f, -100f)
        assertEquals(HomeSwipeAction.OPEN_DRAWER, tracker.finish(0, false))
        assertEquals(HomeSwipeAction.NONE, tracker.finish(0, false))
    }
}
