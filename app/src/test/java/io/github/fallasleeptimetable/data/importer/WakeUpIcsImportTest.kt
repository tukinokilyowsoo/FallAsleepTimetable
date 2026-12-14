package io.github.fallasleeptimetable.data.importer

import io.github.fallasleeptimetable.data.CourseEntity
import io.github.fallasleeptimetable.data.CourseSessionEntity
import io.github.fallasleeptimetable.data.CourseWithSessions
import io.github.fallasleeptimetable.data.TermEntity
import io.github.fallasleeptimetable.data.TimeSlotEntity
import io.github.fallasleeptimetable.domain.sessionActiveInWeek
import io.github.fallasleeptimetable.domain.weekStartFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * WakeUp 6.1.70 实际导出的“日历文件”结构回归样本（已脱敏）。
 *
 * 样本保留 WakeUp 的真实格式：VTIMEZONE + TZID、RRULE UNTIL、同一课程因教师变化拆成多段、
 * 隔周事件、以及嵌套 VALARM。第 1 周从 2026-09-07（周一）开始。
 */
class WakeUpIcsImportTest {

    private val term = TermEntity(
        id = 1,
        name = "2026 秋",
        startDateEpochDay = LocalDate.of(2026, 9, 2).toEpochDay(),
        totalWeeks = 20,
        periodsPerDay = 12,
        showSaturday = true,
        showSunday = false,
        weekStartDay = 1,
    )

    private val slots = listOf(
        slot(1, 480, 525),
        slot(2, 530, 575),
        slot(3, 590, 635),
        slot(4, 640, 685),
        slot(5, 690, 735),
        slot(6, 840, 885),
        slot(7, 890, 935),
        slot(8, 950, 995),
        slot(9, 1000, 1045),
        slot(10, 1110, 1155),
        slot(11, 1160, 1205),
        slot(12, 1210, 1255),
    )

    private fun slot(period: Int, start: Int, end: Int) = TimeSlotEntity(
        timetableId = 1,
        period = period,
        startMinute = start,
        endMinute = end,
    )

    private fun fixture(): String =
        checkNotNull(javaClass.classLoader?.getResourceAsStream("wakeup-2026.ics")) {
            "缺少 WakeUp 回归样本 wakeup-2026.ics"
        }.bufferedReader(Charsets.UTF_8).use { it.readText() }

    @Test
    fun importsEveryWakeUpCourseAndOccurrence() {
        val parsed = TimetableFileImporter.parse(fixture(), term, slots)

        assertEquals("导入的课表", parsed.name)
        assertEquals(8, parsed.courses.size)
        assertEquals(34, parsed.courses.sumOf { it.sessions.size })
        assertEquals(
            setOf(
                "【调】理论基础",
                "应用统计",
                "【调】学术英语听说",
                "空间信息基础",
                "学术英语读写",
                "体育基础",
                "营养与健康",
                "创新实践",
            ),
            parsed.courses.map { it.name }.toSet(),
        )

        val byName = parsed.courses.associateBy { it.name }
        assertEquals(2, byName.getValue("【调】理论基础").sessions.size)
        assertEquals(2, byName.getValue("应用统计").sessions.size)
        assertEquals(1, byName.getValue("【调】学术英语听说").sessions.size)
        assertEquals(2, byName.getValue("空间信息基础").sessions.size)
        assertEquals(11, byName.getValue("学术英语读写").sessions.size)
        assertEquals(1, byName.getValue("体育基础").sessions.size)
        assertEquals(4, byName.getValue("营养与健康").sessions.size)
        assertEquals(11, byName.getValue("创新实践").sessions.size)
    }

    @Test
    fun everyWakeUpCourseStartsInWeekOneAfterWeekStartIsMonday() {
        val parsed = TimetableFileImporter.parse(fixture(), term, slots)
        val byName = parsed.courses.associateBy { it.name }

        parsed.courses.forEach { course ->
            assertTrue(
                "${course.name} 应至少有一段从第 1 周开始导入",
                course.sessions.isNotEmpty() && course.sessions.any { it.startWeek == 1 },
            )
        }
        assertEquals(
            (1..11).toSet(),
            byName.getValue("学术英语读写").sessions.map { it.startWeek }.toSet(),
        )
        assertEquals(
            listOf(8, 6),
            byName.getValue("应用统计").sessions
                .sortedBy { it.dayOfWeek }
                .map { it.startPeriod },
        )
    }

    @Test
    fun wednesdayCourseAlignsWithWakeUpWeekFifteen() {
        val parsed = TimetableFileImporter.parse(fixture(), term, slots)
        val fitness = parsed.courses.single { it.name == "体育基础" }.sessions.single()

        assertEquals(3, fitness.dayOfWeek)
        assertEquals(6, fitness.startPeriod)
        assertEquals(2, fitness.periodCount)
        assertEquals(
            LocalDate.of(2026, 12, 14),
            weekStartFor(LocalDate.of(2026, 9, 2), 15, 1),
        )
        assertTrue(sessionActiveInWeek(fitness.startWeek, fitness.endWeek, fitness.parity, 15))
    }

    @Test
    fun wakeUpImportExportRoundTripsWithoutLosingSessions() {
        val parsed = TimetableFileImporter.parse(fixture(), term, slots)
        var sessionId = 1L
        val courses = parsed.courses.mapIndexed { index, course ->
            val courseId = (index + 1).toLong()
            CourseWithSessions(
                course = CourseEntity(
                    id = courseId,
                    timetableId = 1,
                    name = course.name,
                    teacher = course.teacher,
                    colorIndex = course.colorIndex,
                ),
                sessions = course.sessions.map { session ->
                    CourseSessionEntity(
                        id = sessionId++,
                        courseId = courseId,
                        dayOfWeek = session.dayOfWeek,
                        startPeriod = session.startPeriod,
                        periodCount = session.periodCount,
                        startWeek = session.startWeek,
                        endWeek = session.endWeek,
                        parity = session.parity,
                        room = session.room,
                    )
                },
            )
        }

        val exported = IcsExporter.build(
            term = term,
            timetableName = "导入的课表",
            courses = courses,
            timeSlots = slots,
        )
        assertEquals(34, Regex("BEGIN:VEVENT").findAll(exported).count())

        val reimported = IcsImporter.parse(exported, term, slots)
        assertEquals(8, reimported.courses.size)
        assertEquals(34, reimported.courses.sumOf { it.sessions.size })
        val fitness = reimported.courses.single { it.name == "体育基础" }.sessions.single()
        assertEquals(3, fitness.dayOfWeek)
        assertEquals(6, fitness.startPeriod)
        assertEquals(2, fitness.periodCount)
        assertEquals(1, fitness.startWeek)
    }
}
