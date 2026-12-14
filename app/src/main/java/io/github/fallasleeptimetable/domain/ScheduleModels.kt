package io.github.fallasleeptimetable.domain

import io.github.fallasleeptimetable.data.CourseWithSessions
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class CourseDraft(
    val name: String,
    val teacher: String?,
    val room: String?,
    val dayOfWeek: Int,
    val startPeriod: Int,
    val periodCount: Int,
    val startWeek: Int,
    val endWeek: Int,
    val parity: Int,
    val colorIndex: Int,
)

data class VisibleSession(
    val courseId: Long,
    val sessionId: Long,
    val name: String,
    val teacher: String?,
    val room: String?,
    val dayOfWeek: Int,
    val startPeriod: Int,
    val periodCount: Int,
    val startWeek: Int,
    val endWeek: Int,
    val parity: Int,
    val colorIndex: Int,
)

/**
 * 第 1 周的起始日期：开学日期当天或之后第一个 [weekStartDay]（1=周一 … 7=周日）。
 *
 * 把“开学日期”和“每周起始日”分开，既能匹配周一开学的常规课表，也允许
 * 非周一开学的学校按自己的周起始日循环；例如 9/2 开学、每周从周一开始时，
 * 第 1 周从 9/7 开始。
 */
fun firstWeekStart(startDate: LocalDate, weekStartDay: Int): LocalDate {
    val target = weekStartDay.coerceIn(1, 7)
    val offset = Math.floorMod(target - startDate.dayOfWeek.value, 7)
    return startDate.plusDays(offset.toLong())
}

fun weekStartFor(startDate: LocalDate, week: Int, weekStartDay: Int): LocalDate =
    firstWeekStart(startDate, weekStartDay).plusWeeks((week - 1).toLong())

fun weekNumberFor(date: LocalDate, startDate: LocalDate, weekStartDay: Int): Int {
    val days = ChronoUnit.DAYS.between(firstWeekStart(startDate, weekStartDay), date)
    return (Math.floorDiv(days, 7L) + 1).toInt()
}

/** 在 [weekStart] 所在的 7 天里，[dayOfWeek] 对应的日期偏移（0..6）。 */
fun weekdayOffset(weekStart: LocalDate, dayOfWeek: Int): Int =
    Math.floorMod(dayOfWeek - weekStart.dayOfWeek.value, 7)

/** 在 [weekStart] 所在的周里，星期 [dayOfWeek] 的实际日期。 */
fun dateForWeekday(weekStart: LocalDate, dayOfWeek: Int): LocalDate =
    weekStart.plusDays(weekdayOffset(weekStart, dayOfWeek).toLong())

/**
 * 一周内星期的展示顺序：从 [weekStart] 的星期开始循环，再按设置过滤周六、周日。
 * 每周起始日不是周一时，表头列顺序也会跟着旋转，保证每一天的日期与星期对齐。
 */
fun weekDayOrder(
    weekStart: LocalDate,
    showSaturday: Boolean,
    showSunday: Boolean,
): List<Int> = buildList {
    val first = weekStart.dayOfWeek.value
    repeat(7) { offset ->
        val day = Math.floorMod(first - 1 + offset, 7) + 1
        if (day == 6 && !showSaturday) return@repeat
        if (day == 7 && !showSunday) return@repeat
        add(day)
    }
}

fun sessionActiveInWeek(startWeek: Int, endWeek: Int, parity: Int, week: Int): Boolean {
    if (week < startWeek || week > endWeek) return false
    return when (parity) {
        1 -> week % 2 == 1
        2 -> week % 2 == 0
        else -> true
    }
}

/** 某一周实际要显示的课程安排。 */
fun visibleSessions(courses: List<CourseWithSessions>, week: Int): List<VisibleSession> =
    courses.flatMap { entry ->
        entry.sessions
            .filter { session ->
                sessionActiveInWeek(session.startWeek, session.endWeek, session.parity, week)
            }
            .map { session ->
                VisibleSession(
                    courseId = entry.course.id,
                    sessionId = session.id,
                    name = entry.course.name,
                    teacher = entry.course.teacher,
                    room = session.room,
                    dayOfWeek = session.dayOfWeek,
                    startPeriod = session.startPeriod,
                    periodCount = session.periodCount,
                    startWeek = session.startWeek,
                    endWeek = session.endWeek,
                    parity = session.parity,
                    colorIndex = entry.course.colorIndex,
                )
            }
    }

/** 同一天课程重叠时分栏；返回每节课所在栏与总栏数。 */
fun assignLanes(sessions: List<VisibleSession>): Pair<Map<Long, Int>, Int> {
    val laneEnds = mutableListOf<Int>()
    val laneOf = mutableMapOf<Long, Int>()
    sessions
        .sortedWith(compareBy({ it.startPeriod }, { it.sessionId }))
        .forEach { session ->
            val end = session.startPeriod + session.periodCount - 1
            val free = laneEnds.indexOfFirst { it < session.startPeriod }
            if (free == -1) {
                laneOf[session.sessionId] = laneEnds.size
                laneEnds.add(end)
            } else {
                laneOf[session.sessionId] = free
                laneEnds[free] = end
            }
        }
    return laneOf to laneEnds.size.coerceAtLeast(1)
}
