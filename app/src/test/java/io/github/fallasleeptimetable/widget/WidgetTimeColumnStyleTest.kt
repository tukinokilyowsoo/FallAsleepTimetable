package io.github.fallasleeptimetable.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetTimeColumnStyleTest {

    @Test
    fun hidingTimesRestoresTheOldPeriodColumn() {
        val style = weekWidgetTimeColumnStyle(showTimes = false, unitDp = 30f)

        assertEquals(26, style.widthDp)
        assertFalse(style.showTimes)
        assertFalse(style.twoLine)
    }

    @Test
    fun normalRowHeightUsesTheTwoLineTimeColumn() {
        val style = weekWidgetTimeColumnStyle(showTimes = true, unitDp = 30f)

        assertEquals(34, style.widthDp)
        assertTrue(style.showTimes)
        assertTrue(style.twoLine)
    }

    @Test
    fun shortRowsFallBackToASingleCompactLine() {
        val style = weekWidgetTimeColumnStyle(showTimes = true, unitDp = 18f)

        assertEquals(50, style.widthDp)
        assertTrue(style.showTimes)
        assertFalse(style.twoLine)
    }

    @Test
    fun twoLineThresholdIsInclusiveAt22Dp() {
        assertTrue(weekWidgetTimeColumnStyle(true, 22f).twoLine)
        assertFalse(weekWidgetTimeColumnStyle(true, 21.9f).twoLine)
    }
}
