package io.github.fallasleeptimetable.ui.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleGesturePolicyTest {

    @Test
    fun headerSnapsWhenAtLeastSixtyPercentCovered() {
        assertTrue(headerSnapTarget(0.6f) == 1f)
        assertTrue(headerSnapTarget(0.9f) == 1f)
    }

    @Test
    fun headerReturnsWhenLessThanSixtyPercentCovered() {
        assertTrue(headerSnapTarget(0f) == 0f)
        assertTrue(headerSnapTarget(0.59f) == 0f)
    }

    @Test
    fun bottomBarOnlyHidesWhenHeaderIsGoneAndListIsAtBottom() {
        assertTrue(shouldHideBottomBar(collapseProgress = 1f, atBottom = true))
        assertFalse(shouldHideBottomBar(collapseProgress = 0.99f, atBottom = true))
        assertFalse(shouldHideBottomBar(collapseProgress = 1f, atBottom = false))
    }
}
