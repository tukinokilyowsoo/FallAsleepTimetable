package io.github.fallasleeptimetable.widget

/**
 * 周课表时间栏的布局选择。
 *
 * 行高足够时，每节显示“节号 + 开始时间 / 结束时间”两行；行高过小则改成单行
 * “节号 开始–结束”，避免文字被行高截断。关闭时间显示时恢复旧的 26dp 节号栏。
 */
internal data class WidgetTimeColumnStyle(
    val widthDp: Int,
    val twoLine: Boolean,
    val showTimes: Boolean,
)

internal fun weekWidgetTimeColumnStyle(
    showTimes: Boolean,
    unitDp: Float,
): WidgetTimeColumnStyle = when {
    !showTimes -> WidgetTimeColumnStyle(
        widthDp = 26,
        twoLine = false,
        showTimes = false,
    )

    unitDp >= 22f -> WidgetTimeColumnStyle(
        widthDp = 34,
        twoLine = true,
        showTimes = true,
    )

    else -> WidgetTimeColumnStyle(
        widthDp = 50,
        twoLine = false,
        showTimes = true,
    )
}
