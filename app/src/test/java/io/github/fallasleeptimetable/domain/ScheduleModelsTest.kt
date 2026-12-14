package io.github.fallasleeptimetable.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class ScheduleModelsTest {

    @Test
    fun mondayWeekStartAlignsWakeUpWeeksWhenTermOpensMidweek() {
        // 2026-09-02 周三开学，每周从周一开始：第 1 周从 9/7 开始。
        val start = LocalDate.of(2026, 9, 2)

        assertEquals(LocalDate.of(2026, 9, 7), firstWeekStart(start, 1))
        assertEquals(LocalDate.of(2026, 12, 14), weekStartFor(start, 15, 1))
        assertEquals(15, weekNumberFor(LocalDate.of(2026, 12, 14), start, 1))
        assertEquals(15, weekNumberFor(LocalDate.of(2026, 12, 20), start, 1))
        assertEquals(16, weekNumberFor(LocalDate.of(2026, 12, 21), start, 1))
        assertEquals(1, weekNumberFor(LocalDate.of(2026, 9, 7), start, 1))
        assertEquals(0, weekNumberFor(LocalDate.of(2026, 9, 6), start, 1))
    }

    @Test
    fun wednesdayWeekStartKeepsMidweekSchoolWeeks() {
        val start = LocalDate.of(2026, 9, 2)

        assertEquals(start, firstWeekStart(start, 3))
        assertEquals(LocalDate.of(2026, 12, 9), weekStartFor(start, 15, 3))
        assertEquals(15, weekNumberFor(LocalDate.of(2026, 12, 14), start, 3))
        assertEquals(15, weekNumberFor(LocalDate.of(2026, 12, 15), start, 3))
        assertEquals(16, weekNumberFor(LocalDate.of(2026, 12, 16), start, 3))
    }

    @Test
    fun weekdayDatesFollowWeekStart() {
        val start = LocalDate.of(2026, 9, 2)
        val week15Start = weekStartFor(start, 15, 1)

        assertEquals(DayOfWeek.MONDAY, week15Start.dayOfWeek)
        assertEquals(LocalDate.of(2026, 12, 14), dateForWeekday(week15Start, 1))
        assertEquals(LocalDate.of(2026, 12, 15), dateForWeekday(week15Start, 2))
        assertEquals(LocalDate.of(2026, 12, 16), dateForWeekday(week15Start, 3))
        assertEquals(LocalDate.of(2026, 12, 20), dateForWeekday(week15Start, 7))
        assertEquals(LocalDate.of(2026, 12, 20), week15Start.plusDays(6))
    }

    @Test
    fun weekDayOrderRotatesFromWeekStart() {
        val monday = LocalDate.of(2026, 9, 7)
        val wednesday = LocalDate.of(2026, 9, 2)

        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7), weekDayOrder(monday, true, true))
        assertEquals(listOf(1, 2, 3, 4, 5, 6), weekDayOrder(monday, true, false))
        assertEquals(listOf(3, 4, 5, 6, 1, 2), weekDayOrder(wednesday, true, false))
        assertEquals(listOf(3, 4, 5, 1, 2), weekDayOrder(wednesday, false, false))
    }

    @Test
    fun everyWeekStartDayProducesAValidSevenDayWeek() {
        val start = LocalDate.of(2026, 9, 2)

        for (weekStartDay in 1..7) {
            val first = firstWeekStart(start, weekStartDay)
            val order = weekDayOrder(first, true, true)

            assertEquals(weekStartDay, first.dayOfWeek.value)
            assertEquals(weekStartDay, order.first())
            assertEquals(first, dateForWeekday(first, order.first()))
            assertEquals(first.plusDays(6), dateForWeekday(first, order.last()))
        }
    }

    @Test
    fun datesBeforeFirstWeekAreBeforeWeekOne() {
        val start = LocalDate.of(2026, 9, 2)

        assertEquals(0, weekNumberFor(LocalDate.of(2026, 9, 6), start, 1))
        assertEquals(0, weekNumberFor(LocalDate.of(2026, 8, 31), start, 1))
    }

    @Test
    fun invalidWeekStartDayFallsBackInsideMondayToSunday() {
        val start = LocalDate.of(2026, 9, 2)

        assertEquals(firstWeekStart(start, 1), firstWeekStart(start, 0))
        assertEquals(firstWeekStart(start, 7), firstWeekStart(start, 99))
    }
}
