package io.github.fallasleeptimetable.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class ScheduleModelsTest {

    @Test
    fun weekOneStartsOnTermStartDate() {
        // 2026-09-02 是周三；周三开学时第 1 周就是 9/2–9/8。
        val start = LocalDate.of(2026, 9, 2)

        assertEquals(start, weekStartFor(start, 1))
        assertEquals(LocalDate.of(2026, 12, 9), weekStartFor(start, 15))
        assertEquals(LocalDate.of(2026, 12, 16), weekStartFor(start, 16))
    }

    @Test
    fun weekNumberCountsSevenDayWeeksFromTermStart() {
        val start = LocalDate.of(2026, 9, 2)

        assertEquals(1, weekNumberFor(LocalDate.of(2026, 9, 2), start))
        assertEquals(1, weekNumberFor(LocalDate.of(2026, 9, 8), start))
        assertEquals(2, weekNumberFor(LocalDate.of(2026, 9, 9), start))
        assertEquals(15, weekNumberFor(LocalDate.of(2026, 12, 14), start))
        assertEquals(15, weekNumberFor(LocalDate.of(2026, 12, 15), start))
        assertEquals(16, weekNumberFor(LocalDate.of(2026, 12, 16), start))
    }

    @Test
    fun weekRangesKeepCurrentWeekWhenTermStartsOnWednesday() {
        val start = LocalDate.of(2026, 9, 2)
        val week15Start = weekStartFor(start, 15)

        assertEquals(DayOfWeek.WEDNESDAY, week15Start.dayOfWeek)
        assertEquals(LocalDate.of(2026, 12, 15), week15Start.plusDays(6))
        assertEquals(15, weekNumberFor(LocalDate.of(2026, 12, 14), start))
    }

    @Test
    fun weekdayDatesFollowTermStartWeekday() {
        val start = LocalDate.of(2026, 9, 2)
        val week15Start = weekStartFor(start, 15)

        assertEquals(LocalDate.of(2026, 12, 9), dateForWeekday(week15Start, 3))
        assertEquals(LocalDate.of(2026, 12, 14), dateForWeekday(week15Start, 1))
        assertEquals(LocalDate.of(2026, 12, 15), dateForWeekday(week15Start, 2))
        assertEquals(LocalDate.of(2026, 12, 13), dateForWeekday(week15Start, 7))
    }

    @Test
    fun weekDayOrderRotatesFromTermStartWeekday() {
        val start = LocalDate.of(2026, 9, 2)

        assertEquals(listOf(3, 4, 5, 6, 7, 1, 2), weekDayOrder(start, true, true))
        assertEquals(listOf(3, 4, 5, 6, 1, 2), weekDayOrder(start, true, false))
        assertEquals(listOf(3, 4, 5, 1, 2), weekDayOrder(start, false, false))
    }

    @Test
    fun mondayStartKeepsMondayFirstOrder() {
        val start = LocalDate.of(2026, 9, 7)
        val weekStart = weekStartFor(start, 1)

        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7), weekDayOrder(start, true, true))
        assertEquals(weekStart, dateForWeekday(weekStart, 1))
        assertEquals(LocalDate.of(2026, 9, 13), dateForWeekday(weekStart, 7))
    }

    @Test
    fun sundayStartRotatesWeek() {
        val start = LocalDate.of(2026, 9, 6)

        assertEquals(listOf(7, 1, 2, 3, 4, 5, 6), weekDayOrder(start, true, true))
        assertEquals(start, dateForWeekday(start, 7))
        assertEquals(start.plusDays(6), dateForWeekday(start, 6))
    }

    @Test
    fun everyStartWeekdayDescribesAFullSevenDayWeek() {
        val monday = LocalDate.of(2026, 9, 7)
        for (offset in 0L..6L) {
            val start = monday.plusDays(offset)
            val order = weekDayOrder(start, true, true)

            assertEquals(start.dayOfWeek.value, order.first())
            assertEquals(start, dateForWeekday(start, order.first()))
            assertEquals(start.plusDays(6), dateForWeekday(start, order.last()))
        }
    }

    @Test
    fun datesBeforeStartAreNotInWeekOne() {
        val start = LocalDate.of(2026, 9, 2)

        assertEquals(0, weekNumberFor(LocalDate.of(2026, 9, 1), start))
        assertEquals(0, weekNumberFor(LocalDate.of(2026, 8, 31), start))
    }
}
