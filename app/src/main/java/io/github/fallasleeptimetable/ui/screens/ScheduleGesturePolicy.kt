package io.github.fallasleeptimetable.ui.screens

/** 卡片盖住标题栏超过这个比例后松手，就自动吸附到全屏。 */
internal const val HEADER_SNAP_THRESHOLD = 0.6f

internal fun headerSnapTarget(progress: Float): Float =
    if (progress >= HEADER_SNAP_THRESHOLD) 1f else 0f

/** 只有卡片已经推满、课表也滚到底时，才允许把底部导航藏起来。 */
internal fun shouldHideBottomBar(collapseProgress: Float, atBottom: Boolean): Boolean =
    collapseProgress >= 1f && atBottom
