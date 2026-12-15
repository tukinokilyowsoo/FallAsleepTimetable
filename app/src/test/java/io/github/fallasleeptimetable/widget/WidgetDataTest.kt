package io.github.fallasleeptimetable.widget

import io.github.fallasleeptimetable.data.CourseEntity
import io.github.fallasleeptimetable.data.CourseSessionEntity
import io.github.fallasleeptimetable.data.CourseWithSessions
import io.github.fallasleeptimetable.data.TermEntity
import io.github.fallasleeptimetable.data.TimeSlotEntity
import io.github.fallasleeptimetable.data.TimetableEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WidgetDataTest {

    private val term = TermEntity(
        id = 1,
        name = "测试学期",
        startDateEpochDay = LocalDate.of(2026, 9, 2).toEpochDay(),
        totalWeeks = 20,
        periodsPerDay = 12,
        showSaturday = true,
        showSunday = false,
        weekStartDay = 1,
    )

    private val timetable = TimetableEntity(
        id = 1,
        termId = 1,
        name = "测试课表",
        periodsPerDay = 12,
    )

    private val course = CourseWithSessions(
        course = CourseEntity(
            id = 1,
            timetableId = 1,
            name = "测试课程",
            teacher = "测试教师",
            colorIndex = 2,
        ),
        sessions = listOf(
            CourseSessionEntity(
                id = 11,
                courseId = 1,
                dayOfWeek = 1,
                startPeriod = 3,
                periodCount = 2,
                startWeek = 1,
                endWeek = 16,
                room = "教学楼 A-101",
            ),
        ),
    )

    private val slots = listOf(
        TimeSlotEntity(
            timetableId = 1,
            period = 3,
            startMinute = 9 * 60 + 50,
            endMinute = 10 * 60 + 35,
        ),
        TimeSlotEntity(
            timetableId = 1,
            period = 4,
            startMinute = 10 * 60 + 40,
            endMinute = 11 * 60 + 25,
        ),
    )

    @Test
    fun sessionsForWeekCarriesFirstStartAndLastEndTimes() {
        val data = WidgetData(
            term = term,
            timetable = timetable,
            courses = listOf(course),
            timeSlots = slots,
        )

        val session = data.sessionsForWeek(15).single()

        assertEquals(3, session.startPeriod)
        assertEquals(4, session.startPeriod + session.periodCount - 1)
        assertEquals(9 * 60 + 50, session.startMinute)
        assertEquals(11 * 60 + 25, session.endMinute)
    }

    @Test
    fun sessionsWithMissingEndSlotAreSkipped() {
        val data = WidgetData(
            term = term,
            timetable = timetable,
            courses = listOf(course),
            timeSlots = slots.take(1),
        )

        assertTrue(data.sessionsForWeek(15).isEmpty())
    }

    @Test
    fun weekWidgetShowsTimesByDefault() {
        assertTrue(WidgetConfig().showTimes)
    }
}
