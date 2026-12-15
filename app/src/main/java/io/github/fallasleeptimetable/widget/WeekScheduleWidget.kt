package io.github.fallasleeptimetable.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import io.github.fallasleeptimetable.domain.weekDayOrder
import io.github.fallasleeptimetable.domain.weekStartFor
import io.github.fallasleeptimetable.ui.formatMinutes
import java.time.LocalDate

class WeekScheduleWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val data = WidgetDataLoader.load(context, appWidgetId)
        provideContent {
            val size = LocalSize.current
            WeekScheduleContent(context, data, size.width, size.height)
        }
    }
}

class WeekScheduleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeekScheduleWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        appWidgetIds.forEach { WidgetConfigStore.delete(context, it) }
    }
}

@Composable
private fun WeekScheduleContent(
    context: Context,
    data: WidgetData?,
    width: Dp,
    height: Dp,
) {
    val palette = widgetPalette(context)
    val today = LocalDate.now()

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(palette.background))
            .cornerRadius(20.dp)
            .padding(8.dp),
    ) {
        if (data == null) {
            Text(
                text = "打开 FallAsleep 课程表添加课表",
                style = TextStyle(
                    fontSize = 11.sp,
                    color = ColorProvider(palette.secondaryText),
                ),
            )
        } else {
            val actualWeek = data.actualWeek(today).coerceIn(1, data.term.totalWeeks)
            val week = actualWeek
            val sessions = data.sessionsForWeek(week)
            val days = weekDayOrder(
                weekStart = weekStartFor(
                    startDate = LocalDate.ofEpochDay(data.term.startDateEpochDay),
                    week = 1,
                    weekStartDay = data.term.weekStartDay,
                ),
                showSaturday = data.term.showSaturday,
                showSunday = data.term.showSunday,
            )

            val periods = data.timetable.periodsPerDay.coerceAtLeast(1)
            val gridHeight = (height - 64.dp).coerceAtLeast(96.dp)
            val unit = (gridHeight / periods).coerceIn(12.dp, 36.dp)
            val periodSlots = data.timeSlots.associateBy { it.period }
            val timeStyle = weekWidgetTimeColumnStyle(
                showTimes = data.config.showTimes,
                unitDp = unit.value,
            )
            val showTimes = timeStyle.showTimes
            val twoLineTimes = timeStyle.twoLine
            val timeColumnWidth = timeStyle.widthDp.dp
            // Glance 的普通 Column 在部分启动器上超过 10 个子项会被截断，按 6 节一组拆开。
            val periodChunks = (1..periods).chunked(6)

            Text(
                text = "第 $week 周",
                modifier = GlanceModifier.fillMaxWidth(),
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = ColorProvider(palette.text),
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
            )

            Row(modifier = GlanceModifier.fillMaxWidth().padding(top = 2.dp)) {
                Spacer(modifier = GlanceModifier.width(timeColumnWidth))
                days.forEach { day ->
                    val isToday = week == actualWeek && day == today.dayOfWeek.value
                    Text(
                        text = dayShort(day),
                        modifier = GlanceModifier.defaultWeight().padding(horizontal = 1.dp),
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                            color = ColorProvider(
                                if (isToday) palette.text else palette.secondaryText,
                            ),
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )
                }
            }

            Row(modifier = GlanceModifier.fillMaxWidth()) {
                when {
                    !showTimes -> {
                        Column(
                            modifier = GlanceModifier
                                .width(timeColumnWidth)
                                .height(unit * periods),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            periodChunks.forEach { chunk ->
                                Column(
                                    modifier = GlanceModifier.height(unit * chunk.size),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    chunk.forEach { period ->
                                        Text(
                                            text = "$period",
                                            modifier = GlanceModifier.height(unit),
                                            style = TextStyle(
                                                fontSize = 8.sp,
                                                color = ColorProvider(palette.secondaryText),
                                                textAlign = TextAlign.Center,
                                            ),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    twoLineTimes -> {
                        Column(
                            modifier = GlanceModifier
                                .width(timeColumnWidth)
                                .height(unit * periods),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            periodChunks.forEach { chunk ->
                                Column(
                                    modifier = GlanceModifier.height(unit * chunk.size),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    chunk.forEach { period ->
                                        val slot = periodSlots[period]
                                        Column(
                                            modifier = GlanceModifier.height(unit),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Text(
                                                text = if (slot != null) {
                                                    "$period ${formatMinutes(slot.startMinute)}"
                                                } else {
                                                    "$period"
                                                },
                                                style = TextStyle(
                                                    fontSize = 7.sp,
                                                    color = ColorProvider(palette.secondaryText),
                                                    textAlign = TextAlign.Center,
                                                ),
                                                maxLines = 1,
                                            )
                                            if (slot != null) {
                                                Text(
                                                    text = "–${formatMinutes(slot.endMinute)}",
                                                    style = TextStyle(
                                                        fontSize = 7.sp,
                                                        color = ColorProvider(
                                                            palette.secondaryText,
                                                        ),
                                                        textAlign = TextAlign.Center,
                                                    ),
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        Column(
                            modifier = GlanceModifier
                                .width(timeColumnWidth)
                                .height(unit * periods),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            periodChunks.forEach { chunk ->
                                Column(
                                    modifier = GlanceModifier.height(unit * chunk.size),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    chunk.forEach { period ->
                                        val slot = periodSlots[period]
                                        Text(
                                            text = if (slot != null) {
                                                "$period ${formatMinutes(slot.startMinute)}" +
                                                    "–${formatMinutes(slot.endMinute)}"
                                            } else {
                                                "$period"
                                            },
                                            modifier = GlanceModifier.height(unit),
                                            style = TextStyle(
                                                fontSize = 6.sp,
                                                color = ColorProvider(palette.secondaryText),
                                                textAlign = TextAlign.Center,
                                            ),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                days.forEach { day ->
                    val daySessions = sessions
                        .filter { it.dayOfWeek == day }
                        .sortedBy { it.startPeriod }
                    val (laneOf, laneCount) = assignLanes(daySessions)

                    Row(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .height(unit * periods),
                    ) {
                        repeat(laneCount) { lane ->
                            Column(modifier = GlanceModifier.defaultWeight()) {
                                var cursor = 1
                                daySessions
                                    .filter { laneOf[it.sessionId] == lane }
                                    .chunked(4)
                                    .forEach { group ->
                                        // 每 4 门课一组，避免同一天课程很多时触发
                                        // Glance Column 的 10 个子项截断。
                                        Column {
                                            val firstStart = group.first().startPeriod
                                            if (firstStart > cursor) {
                                                Spacer(
                                                    modifier = GlanceModifier.height(
                                                        unit * (firstStart - cursor),
                                                    ),
                                                )
                                                cursor = firstStart
                                            }
                                            group.forEach { session ->
                                                if (session.startPeriod > cursor) {
                                                    Spacer(
                                                        modifier = GlanceModifier.height(
                                                            unit * (session.startPeriod - cursor),
                                                        ),
                                                    )
                                                    cursor = session.startPeriod
                                                }
                                                val colorIndex =
                                                    ((session.colorIndex % 6) + 6) % 6
                                                Box(
                                                    modifier = GlanceModifier
                                                        .fillMaxWidth()
                                                        .height(unit * session.periodCount)
                                                        .padding(1.dp)
                                                        .background(
                                                            ColorProvider(
                                                                palette.containers[colorIndex],
                                                            ),
                                                        )
                                                        .cornerRadius(6.dp)
                                                        .padding(2.dp),
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = session.name,
                                                            style = TextStyle(
                                                                fontSize = 8.sp,
                                                                color = ColorProvider(
                                                                    palette.onContainers[
                                                                        colorIndex
                                                                    ],
                                                                ),
                                                            ),
                                                            maxLines = 6,
                                                        )
                                                        if (data.config.showRoom) {
                                                            session.room
                                                                ?.takeIf { it.isNotBlank() }
                                                                ?.let { room ->
                                                                    Text(
                                                                        text = room,
                                                                        style = TextStyle(
                                                                            fontSize = 7.sp,
                                                                            color = ColorProvider(
                                                                                palette.onContainers[
                                                                                    colorIndex
                                                                                ],
                                                                            ),
                                                                        ),
                                                                        maxLines = 1,
                                                                    )
                                                                }
                                                        }
                                                    }
                                                }
                                                cursor = session.startPeriod + session.periodCount
                                            }
                                        }
                                    }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun assignLanes(
    sessions: List<WidgetSession>,
): Pair<Map<Long, Int>, Int> {
    val laneEnds = mutableListOf<Int>()
    val laneOf = mutableMapOf<Long, Int>()

    sessions.sortedWith(compareBy({ it.startPeriod }, { it.sessionId }))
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

private fun dayShort(dayOfWeek: Int): String = when (dayOfWeek) {
    1 -> "一"
    2 -> "二"
    3 -> "三"
    4 -> "四"
    5 -> "五"
    6 -> "六"
    else -> "日"
}
