package dev.monolith.launcher.ui

import kotlin.math.abs

internal enum class HomeSwipeAction {
    NONE, SHOW_EDITORIAL, SHOW_MINIMAL, OPEN_DRAWER, COLLAPSE_ORBIT
}

/** Independent launcher gesture arbitration. Distances are in dp, not pixels.
 * Once movement clearly favors an axis and direction, a diagonal turn or
 * reversal cannot silently become a different navigation action.
 */
internal class HomeSwipeTracker {
    private var x = 0f
    private var y = 0f
    private var locked: Direction? = null
    private enum class Direction { LEFT, RIGHT, UP, DOWN }

    fun reset() {
        x = 0f
        y = 0f
        locked = null
    }

    fun move(dx: Float, dy: Float) {
        if (!dx.isFinite() || !dy.isFinite()) return
        x += dx
        y += dy
        if (locked == null && maxOf(abs(x), abs(y)) >= 24f) {
            locked = direction()
        }
    }

    private fun direction(): Direction? = when {
        abs(x) > abs(y) * 1.25f -> if (x < 0) Direction.LEFT else Direction.RIGHT
        abs(y) > abs(x) * 1.25f -> if (y < 0) Direction.UP else Direction.DOWN
        else -> null
    }

    fun finish(page: Int, orbitOpen: Boolean): HomeSwipeAction {
        val finalDirection = direction()
        val accepted = finalDirection != null && finalDirection == locked
        val action = if (!accepted) HomeSwipeAction.NONE else when (finalDirection) {
            Direction.LEFT -> if (x < -70f && (page == 0 || orbitOpen))
                HomeSwipeAction.SHOW_EDITORIAL else HomeSwipeAction.NONE
            Direction.RIGHT -> if (x > 70f && (page != 0 || orbitOpen))
                HomeSwipeAction.SHOW_MINIMAL else HomeSwipeAction.NONE
            Direction.UP -> if (y < -74f) HomeSwipeAction.OPEN_DRAWER else HomeSwipeAction.NONE
            Direction.DOWN -> if (y > 80f && orbitOpen) HomeSwipeAction.COLLAPSE_ORBIT
                else if (y > 80f && page != 0) HomeSwipeAction.SHOW_MINIMAL
                else HomeSwipeAction.NONE
            null -> HomeSwipeAction.NONE
        }
        reset()
        return action
    }
}
