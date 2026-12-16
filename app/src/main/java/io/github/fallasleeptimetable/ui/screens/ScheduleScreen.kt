package io.github.fallasleeptimetable.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import io.github.fallasleeptimetable.data.TermEntity
import io.github.fallasleeptimetable.domain.CourseDraft
import io.github.fallasleeptimetable.domain.VisibleSession
import kotlin.math.absoluteValue
import io.github.fallasleeptimetable.domain.assignLanes
import io.github.fallasleeptimetable.domain.dateForWeekday
import io.github.fallasleeptimetable.domain.visibleSessions
import io.github.fallasleeptimetable.domain.weekDayOrder
import io.github.fallasleeptimetable.domain.weekStartFor
import io.github.fallasleeptimetable.ui.ScheduleUiState
import io.github.fallasleeptimetable.ui.dayLabel
import io.github.fallasleeptimetable.ui.dayShortLabel
import io.github.fallasleeptimetable.ui.formatMinutes
import io.github.fallasleeptimetable.ui.periodLabel
import io.github.fallasleeptimetable.ui.weekRangeLabel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val weekDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("MM/dd")
private val timeColumnWidth = 50.dp
private val timeColumnWidthWithoutEndTime = 40.dp
private val compactTimeColumnWidth = 44.dp
private val compactTimeColumnWidthWithoutEndTime = 38.dp
private val scheduleTopBarHeight = 64.dp
private val scheduleCardShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    state: ScheduleUiState,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onJumpToCurrentWeek: () -> Unit,
    onJumpToWeek: (Int) -> Unit = {},
    showEndTime: Boolean = true,
    showTeacher: Boolean = false,
    showRoom: Boolean = true,
    onDeleteCourse: (Long) -> Unit,
    onEditRequest: (EditorRequest) -> Unit,
    onCreateTimetableRequest: () -> Unit,
    onShareClick: () -> Unit,
    onRenameTimetable: (Long, String) -> Unit = { _, _ -> },
    onScheduleScroll: (scrollingDown: Boolean) -> Unit = {},
    isBottomBarVisible: Boolean = true,
    onHeaderCollapsedChanged: (Boolean) -> Unit = {},
) {
    val term = state.term
    var detailSession by remember { mutableStateOf<VisibleSession?>(null) }
    var showWeekPicker by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    // 标题栏可被整张课表卡片盖住；0 = 标题栏完全露出，1 = 完全收起。
    var collapseProgress by remember { mutableFloatStateOf(0f) }
    var scheduleAtBottom by remember { mutableStateOf(false) }
    // 每一周各自记录是否滚到底部，横向翻页后导航栏隐藏条件只跟随当前页。
    val atBottomByWeek = remember { mutableStateMapOf<Int, Boolean>() }
    var dragInProgress by remember { mutableStateOf(false) }
    var snapJob by remember { mutableStateOf<Job?>(null) }
    var swipeWeekInProgress by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    // 状态栏隐藏后 Compose inset 会归零；记住可见时的高度，收起动画仍按完整高度计算。
    val liveStatusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var statusBarHeight by remember { mutableStateOf(liveStatusBarHeight) }
    LaunchedEffect(liveStatusBarHeight) {
        if (liveStatusBarHeight > 0.dp) {
            statusBarHeight = liveStatusBarHeight
        }
    }
    val collapseHeightPx = with(density) {
        (statusBarHeight + scheduleTopBarHeight).toPx()
    }
    val headerCollapsed = collapseProgress >= 0.999f
    LaunchedEffect(headerCollapsed) {
        onHeaderCollapsedChanged(headerCollapsed)
    }
    LaunchedEffect(state.selectedTimetable?.id) {
        snapJob?.cancel()
        snapJob = null
        dragInProgress = false
        collapseProgress = 0f
        swipeWeekInProgress = false
        onScheduleScroll(false)
    }
    LaunchedEffect(state.currentWeek) {
        // 抬头和底部导航都收起时，左右滑周只翻页，不把两层 chrome 重新拉出来。
        val preserveChrome = swipeWeekInProgress &&
            collapseProgress >= 0.999f &&
            !isBottomBarVisible
        if (!preserveChrome) {
            snapJob?.cancel()
            snapJob = null
            dragInProgress = false
            collapseProgress = 0f
            onScheduleScroll(false)
        }
        swipeWeekInProgress = false
    }
    val currentWeekAtBottom = atBottomByWeek[state.currentWeek] == true
    LaunchedEffect(currentWeekAtBottom) {
        scheduleAtBottom = currentWeekAtBottom
    }
    val haptics = LocalHapticFeedback.current
    val prevWeekWithHaptic = {
        swipeWeekInProgress = false
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onPrevWeek()
    }
    val nextWeekWithHaptic = {
        swipeWeekInProgress = false
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onNextWeek()
    }
    val jumpToCurrentWeek = {
        swipeWeekInProgress = false
        onJumpToCurrentWeek()
    }
    val swipeWeekWithHaptic: (Int) -> Unit = { week ->
        swipeWeekInProgress = true
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onJumpToWeek(week)
    }
    val onEmptyBoardClick: (ScheduleUiState, Int, Int) -> Unit = { pageState, day, period ->
        pageState.term?.let { pageTerm ->
            onEditRequest(
                EditorRequest(
                    dayOfWeek = day,
                    startPeriod = period,
                    periodCount = 2.coerceAtMost(pageState.periodsPerDay - period + 1),
                    startWeek = 1,
                    endWeek = pageTerm.totalWeeks,
                    colorIndex = pageState.courses.size % 6,
                ),
            )
        }
    }
    val currentOnScheduleScroll by rememberUpdatedState(onScheduleScroll)
    val scheduleScrollConnection = remember(collapseHeightPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                // 负值是手指上推、课表向下滚动。
                if (available.y < 0f) {
                    // 先把整张课表卡片推上去盖住标题栏，推满后才允许课表内容滚动。
                    if (dragInProgress && collapseProgress < 1f) {
                        val remaining = (1f - collapseProgress) * collapseHeightPx
                        val consume = maxOf(available.y, -remaining)
                        collapseProgress = (
                            collapseProgress - consume / collapseHeightPx
                            ).coerceIn(0f, 1f)
                        return Offset(0f, consume)
                    }
                    if (shouldHideBottomBar(collapseProgress, scheduleAtBottom)) {
                        currentOnScheduleScroll(true)
                    }
                } else if (available.y > 0f) {
                    currentOnScheduleScroll(false)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                // 课表已经到顶时，继续下拉就先把卡片放下来露出标题栏。
                if (available.y > 0f && dragInProgress && collapseProgress > 0f) {
                    val remaining = collapseProgress * collapseHeightPx
                    val consume = minOf(available.y, remaining)
                    collapseProgress = (
                        collapseProgress - consume / collapseHeightPx
                        ).coerceIn(0f, 1f)
                    return Offset(0f, consume)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                // 卡片还没吸附到位时先让它完成动画，不把惯性传给课表内容。
                return if (collapseProgress > 0f && collapseProgress < 1f) {
                    Velocity(0f, available.y)
                } else {
                    Velocity.Zero
                }
            }
        }
    }

    val topGap = (statusBarHeight + scheduleTopBarHeight) * (1f - collapseProgress)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .nestedScroll(scheduleScrollConnection)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    snapJob?.cancel()
                    snapJob = null
                    dragInProgress = true
                    var pressed = true
                    while (pressed) {
                        pressed = awaitPointerEvent(PointerEventPass.Final)
                            .changes.any { it.pressed }
                    }
                    dragInProgress = false
                    val current = collapseProgress
                    if (current > 0f && current < 1f) {
                        val target = headerSnapTarget(current)
                        snapJob = scope.launch {
                            val animation = Animatable(
                                initialValue = current,
                                visibilityThreshold = 0.001f,
                            )
                            animation.animateTo(
                                targetValue = target,
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                            ) {
                                collapseProgress = value
                            }
                            snapJob = null
                        }
                    }
                }
            },
    ) {
        TopAppBar(
            title = {
                val timetableName = state.selectedTimetable?.name ?: "课表"
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            enabled = state.selectedTimetable != null,
                            onClickLabel = "编辑课表名称",
                        ) { showRenameDialog = true }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = timetableName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            actions = {
                IconButton(onClick = onShareClick) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = "分享与导出",
                    )
                }
            },
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                )
                .padding(top = topGap),
        ) {
            when {
                !state.ready -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                term == null || state.selectedTimetable == null -> {
                    NoTimetableState(
                        modifier = Modifier.align(Alignment.Center),
                        onCreate = onCreateTimetableRequest,
                    )
                }

                else -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        // 平板双栏保留原来的外侧留白；手机卡片通栏到标题栏下和底部导航上，底部不设圆角。
                        val expanded = maxWidth - 32.dp >= 840.dp
                        if (expanded) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                WeekBoardPanel(
                                    state = state,
                                    onPrevWeek = prevWeekWithHaptic,
                                    onNextWeek = nextWeekWithHaptic,
                                    onJumpToCurrentWeek = jumpToCurrentWeek,
                                    onOpenWeekPicker = { showWeekPicker = true },
                                    modifier = Modifier.weight(2f).fillMaxHeight(),
                                ) {
                                    WeekPager(
                                        state = state,
                                        showEndTime = showEndTime,
                                        showTeacher = showTeacher,
                                        showRoom = showRoom,
                                        onJumpToWeek = swipeWeekWithHaptic,
                                        onAtBottomChanged = { week, atBottom ->
                                            atBottomByWeek[week] = atBottom
                                        },
                                        onEmptyClick = onEmptyBoardClick,
                                        onSessionClick = { detailSession = it },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                AnimatedContent(
                                    targetState = state.currentWeek,
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    transitionSpec = { fadeWeekOverview() },
                                    label = "weekOverviewTransition",
                                ) { animatedWeek ->
                                    val animatedState = state.forWeek(animatedWeek)
                                    val sessions = remember(animatedWeek, state.courses) {
                                        visibleSessions(state.courses, animatedWeek)
                                    }
                                    WeekOverview(
                                        state = animatedState,
                                        sessions = sessions,
                                        onSessionClick = { detailSession = it },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        } else {
                            WeekBoardPanel(
                                state = state,
                                onPrevWeek = prevWeekWithHaptic,
                                onNextWeek = nextWeekWithHaptic,
                                onJumpToCurrentWeek = jumpToCurrentWeek,
                                onOpenWeekPicker = { showWeekPicker = true },
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                WeekPager(
                                    state = state,
                                    showEndTime = showEndTime,
                                    showTeacher = showTeacher,
                                    showRoom = showRoom,
                                    onJumpToWeek = swipeWeekWithHaptic,
                                    onAtBottomChanged = { week, atBottom ->
                                        atBottomByWeek[week] = atBottom
                                    },
                                    onEmptyClick = onEmptyBoardClick,
                                    onSessionClick = { detailSession = it },
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        state.selectedTimetable?.let { timetable ->
            RenameTimetableDialog(
                initialName = timetable.name,
                onDismiss = { showRenameDialog = false },
                onConfirm = { newName ->
                    onRenameTimetable(timetable.id, newName)
                    showRenameDialog = false
                },
            )
        }
    }

    if (showWeekPicker) {
        state.term?.let { term ->
            WeekPickerDialog(
                currentWeek = state.currentWeek,
                actualWeek = state.actualWeek,
                totalWeeks = term.totalWeeks,
                onSelectWeek = { week ->
                    swipeWeekInProgress = false
                    onJumpToWeek(week)
                    showWeekPicker = false
                },
                onDismiss = { showWeekPicker = false },
            )
        }
    }

    detailSession?.let { session ->
        CourseDetailDialog(
            session = session,
            onEdit = {
                onEditRequest(
                    EditorRequest(
                        courseId = session.courseId,
                        sessionId = session.sessionId,
                        name = session.name,
                        teacher = session.teacher ?: "",
                        room = session.room ?: "",
                        dayOfWeek = session.dayOfWeek,
                        startPeriod = session.startPeriod,
                        periodCount = session.periodCount,
                        startWeek = session.startWeek,
                        endWeek = session.endWeek,
                        parity = session.parity,
                        colorIndex = session.colorIndex,
                    ),
                )
                detailSession = null
            },
            onDelete = {
                onDeleteCourse(session.courseId)
                detailSession = null
            },
            onDismiss = { detailSession = null },
        )
    }
}

private fun AnimatedContentTransitionScope<Int>.fadeWeekOverview(): ContentTransform {
    val direction = if (targetState > initialState) 1 else -1
    val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(
        durationMillis = 200,
        easing = FastOutSlowInEasing,
    )
    return (
        slideInHorizontally(slideSpec) { width -> direction * width / 10 } +
            fadeIn(tween(200, delayMillis = 30))
        ).togetherWith(
        slideOutHorizontally(slideSpec) { width -> -direction * width / 10 } +
            fadeOut(tween(120)),
    )
}

private fun ScheduleUiState.forWeek(week: Int): ScheduleUiState {
    val term = term ?: return this
    val start = LocalDate.ofEpochDay(term.startDateEpochDay)
    return copy(
        currentWeek = week,
        isCurrentWeek = week == actualWeek,
        weekStart = weekStartFor(start, week, term.weekStartDay),
    )
}

@Composable
private fun WeekPager(
    state: ScheduleUiState,
    showEndTime: Boolean,
    showTeacher: Boolean,
    showRoom: Boolean,
    onJumpToWeek: (Int) -> Unit,
    onAtBottomChanged: (Int, Boolean) -> Unit,
    onEmptyClick: (ScheduleUiState, Int, Int) -> Unit,
    onSessionClick: (VisibleSession) -> Unit,
    modifier: Modifier = Modifier,
) {
    val term = state.term ?: return
    val totalWeeks = term.totalWeeks.coerceAtLeast(1)
    val pagerState = rememberPagerState(
        initialPage = (state.currentWeek - 1).coerceIn(0, totalWeeks - 1),
        pageCount = { totalWeeks },
    )
    val currentWeek by rememberUpdatedState(state.currentWeek)
    val currentOnJumpToWeek by rememberUpdatedState(onJumpToWeek)
    // 只有用户手指翻页停稳后才写回周次；按钮/跳周触发的程序化滚动不反向写状态。
    var programmaticTarget by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(state.currentWeek, totalWeeks) {
        val target = (state.currentWeek - 1).coerceIn(0, totalWeeks - 1)
        if (pagerState.currentPage != target) {
            programmaticTarget = target
            try {
                pagerState.animateScrollToPage(target)
            } finally {
                if (currentWeek == target + 1) {
                    programmaticTarget = null
                }
            }
        } else {
            programmaticTarget = null
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            if (programmaticTarget == null) {
                val week = page + 1
                if (week != currentWeek) {
                    currentOnJumpToWeek(week)
                }
            }
        }
    }
    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
        beyondViewportPageCount = 1,
    ) { page ->
        val week = page + 1
        val pageState = state.forWeek(week)
        val sessions = remember(week, state.courses) {
            visibleSessions(state.courses, week)
        }
        val pageOffset = (
            (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            ).absoluteValue.coerceIn(0f, 1f)
        WeekBoard(
            state = pageState,
            sessions = sessions,
            showEndTime = showEndTime,
            showTeacher = showTeacher,
            showRoom = showRoom,
            onAtBottomChanged = { atBottom -> onAtBottomChanged(week, atBottom) },
            onEmptyClick = { day, period -> onEmptyClick(pageState, day, period) },
            onSessionClick = onSessionClick,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 1f - pageOffset * 0.2f
                    scaleX = 1f - pageOffset * 0.03f
                    scaleY = 1f - pageOffset * 0.03f
                },
        )
    }
}

@Composable
private fun WeekBoardPanel(
    state: ScheduleUiState,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onJumpToCurrentWeek: () -> Unit,
    onOpenWeekPicker: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = scheduleCardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            WeekBoardHeader(
                state = state,
                onPrevWeek = onPrevWeek,
                onNextWeek = onNextWeek,
                onJumpToCurrentWeek = onJumpToCurrentWeek,
                onOpenWeekPicker = onOpenWeekPicker,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 周标题和按钮留在动画外层，连点时按钮不会被过渡动画带着跑。
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                content()
            }
        }
    }
}

@Composable
private fun WeekBoardHeader(
    state: ScheduleUiState,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onJumpToCurrentWeek: () -> Unit,
    onOpenWeekPicker: () -> Unit,
) {
    val weekStart = state.weekStart
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable(onClickLabel = "选择周次") { onOpenWeekPicker() }
                    .semantics(mergeDescendants = true) {
                        contentDescription = "第 ${state.currentWeek} 周，点击选择周次"
                    },
            ) {
                Text("第 ${state.currentWeek} 周", style = MaterialTheme.typography.titleLarge)
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = weekStart?.let { start ->
                    val end = start.plusDays(6)
                    "${start.format(weekDateFormat)} – ${end.format(weekDateFormat)}"
                } ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (!state.isCurrentWeek) {
            TextButton(onClick = onJumpToCurrentWeek) { Text("本周") }
        }
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(onClick = onPrevWeek) {
            Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "上一周")
        }
        IconButton(onClick = onNextWeek) {
            Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "下一周")
        }
    }
}

@Composable
private fun WeekBoard(
    state: ScheduleUiState,
    sessions: List<VisibleSession>,
    showEndTime: Boolean,
    showTeacher: Boolean,
    showRoom: Boolean,
    onEmptyClick: (Int, Int) -> Unit,
    onSessionClick: (VisibleSession) -> Unit,
    onAtBottomChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val term = state.term ?: return
    val weekStart = state.weekStart
    val days = remember(
        term.startDateEpochDay,
        term.weekStartDay,
        term.showSaturday,
        term.showSunday,
    ) {
        weekDayOrder(
            weekStart = weekStartFor(
                startDate = LocalDate.ofEpochDay(term.startDateEpochDay),
                week = 1,
                weekStartDay = term.weekStartDay,
            ),
            showSaturday = term.showSaturday,
            showSunday = term.showSunday,
        )
    }

    BoxWithConstraints(modifier = modifier) {
        val compact = maxWidth < 600.dp
        val timeWidth = when {
            compact && showEndTime -> compactTimeColumnWidth
            compact -> compactTimeColumnWidthWithoutEndTime
            showEndTime -> timeColumnWidth
            else -> timeColumnWidthWithoutEndTime
        }
        val verticalState = rememberScrollState()
        LaunchedEffect(verticalState, state.selectedTimetable?.id) {
            snapshotFlow {
                verticalState.value >= verticalState.maxValue
            }.collect { atBottom ->
                onAtBottomChanged(atBottom)
            }
        }
        val headerHeight = 44.dp
        val rowHeight = ((maxHeight - headerHeight) / state.periodsPerDay)
            .coerceIn(48.dp, 72.dp)
        val availableDayWidth = (maxWidth - timeWidth) / days.size
        // 横向铺满所有显示的星期，周一至周日（含开启周日时）不再需要横滑。
        val dayWidth = availableDayWidth
        val contentWidth = timeWidth + dayWidth * days.size

        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(modifier = Modifier.width(contentWidth).fillMaxHeight()) {
                Row(modifier = Modifier.fillMaxWidth().height(headerHeight)) {
                    Spacer(modifier = Modifier.width(timeWidth))
                    days.forEach { day ->
                        DayHeader(
                            day = day,
                            date = weekStart?.let { dateForWeekday(it, day) },
                            isToday = day == state.todayDayOfWeek && state.isCurrentWeek,
                            modifier = Modifier.width(dayWidth).fillMaxHeight(),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(verticalState),
                ) {
                    Row(
                        modifier = Modifier
                            .width(contentWidth)
                            .height(rowHeight * state.periodsPerDay),
                    ) {
                        TimeColumn(
                            periods = state.periodsPerDay,
                            rowHeight = rowHeight,
                            slots = state.timeSlots,
                            width = timeWidth,
                            showEndTime = showEndTime,
                        )
                        days.forEach { day ->
                            val daySessions = sessions
                                .filter { it.dayOfWeek == day }
                                .sortedWith(
                                    compareBy({ it.startPeriod }, { it.sessionId }),
                                )
                            DayColumn(
                                day = day,
                                periods = state.periodsPerDay,
                                rowHeight = rowHeight,
                                sessions = daySessions,
                                isToday = day == state.todayDayOfWeek &&
                                    state.isCurrentWeek,
                                compact = compact,
                                showTeacher = showTeacher,
                                showRoom = showRoom,
                                onEmptyClick = { period -> onEmptyClick(day, period) },
                                onSessionClick = onSessionClick,
                                modifier = Modifier.width(dayWidth).fillMaxHeight(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayHeader(
    day: Int,
    date: LocalDate?,
    isToday: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = dayShortLabel(day),
            style = MaterialTheme.typography.labelLarge,
            color = if (isToday) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
        date?.let {
            Text(
                text = it.format(weekDateFormat),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TimeColumn(
    periods: Int,
    rowHeight: Dp,
    slots: List<io.github.fallasleeptimetable.data.TimeSlotEntity>,
    width: Dp,
    showEndTime: Boolean,
) {
    val timeStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.sp,
    )
    Column(modifier = Modifier.width(width).fillMaxHeight()) {
        repeat(periods) { index ->
            val period = index + 1
            val slot = slots.firstOrNull { it.period == period }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight),
                contentAlignment = Alignment.Center,
            ) {
                // 节次作为底层水印，时间叠在上面，省掉单独一节序号列。
                Text(
                    text = period.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 32.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = if (slot == null) 0.5f else 0.34f,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
                if (slot != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatMinutes(slot.startMinute),
                            style = timeStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                        if (showEndTime) {
                            Text(
                                text = formatMinutes(slot.endMinute),
                                style = timeStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayColumn(
    day: Int,
    periods: Int,
    rowHeight: Dp,
    sessions: List<VisibleSession>,
    isToday: Boolean,
    compact: Boolean,
    showTeacher: Boolean,
    showRoom: Boolean,
    onEmptyClick: (Int) -> Unit,
    onSessionClick: (VisibleSession) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val todayTint = MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)
    val (lanes, laneCount) = remember(sessions) { assignLanes(sessions) }

    BoxWithConstraints(modifier = modifier) {
        val dayWidth = maxWidth
        if (isToday) {
            Box(modifier = Modifier.matchParentSize().background(todayTint))
        }

        Canvas(modifier = Modifier.matchParentSize()) {
            val step = rowHeight.toPx()
            for (index in 0..periods) {
                val y = step * index
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f,
                )
            }
        }

        Column(modifier = Modifier.matchParentSize()) {
            repeat(periods) { index ->
                val period = index + 1
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onEmptyClick(period) }
                        .semantics {
                            contentDescription =
                                "${dayLabel(day)}第 $period 节，添加课程"
                            role = Role.Button
                        },
                )
            }
        }

        sessions.forEach { session ->
            val lane = lanes[session.sessionId] ?: 0
            val colors = courseColors(session.colorIndex)
            val blockWidth = dayWidth / laneCount
            val teacher = session.teacher?.takeIf { it.isNotBlank() }
            val room = session.room?.takeIf { it.isNotBlank() }
            val detailLineCount =
                (if (showTeacher && teacher != null) 1 else 0) +
                    (if (showRoom && room != null) 1 else 0)
            val nameMaxLines = when {
                detailLineCount >= 2 -> 1
                compact -> 2
                else -> 3 - detailLineCount
            }
            val description = buildString {
                append(session.name)
                append("，").append(dayLabel(session.dayOfWeek))
                append(" ").append(periodLabel(session.startPeriod, session.periodCount))
                append("，")
                append(weekRangeLabel(session.startWeek, session.endWeek, session.parity))
                room?.let {
                    append("，").append(it)
                }
                teacher?.let {
                    append("，").append(it)
                }
            }
            Box(
                modifier = Modifier
                    .offset(
                        x = blockWidth * lane,
                        y = rowHeight * (session.startPeriod - 1),
                    )
                    .width(blockWidth)
                    .height(rowHeight * session.periodCount)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.container)
                    .clickable { onSessionClick(session) }
                    .semantics(mergeDescendants = true) {
                        contentDescription = description
                        role = Role.Button
                    }
                    .padding(
                        horizontal = if (compact) 3.dp else 6.dp,
                        vertical = if (compact) 2.dp else 4.dp,
                    ),
            ) {
                Column {
                    Text(
                        text = session.name,
                        style = if (compact) {
                            MaterialTheme.typography.labelSmall
                        } else {
                            MaterialTheme.typography.labelMedium
                        },
                        color = colors.content,
                        maxLines = nameMaxLines,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (showTeacher) {
                        teacher?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.content.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (showRoom) {
                        room?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.content.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekOverview(
    state: ScheduleUiState,
    sessions: List<VisibleSession>,
    onSessionClick: (VisibleSession) -> Unit,
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = LocalTime.now()
        }
    }

    val todaySessions = remember(sessions, state.todayDayOfWeek) {
        sessions
            .filter { it.dayOfWeek == state.todayDayOfWeek }
            .sortedBy { it.startPeriod }
    }
    val nowMinutes = now.hour * 60 + now.minute

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                text = "今日课程",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "第 ${state.currentWeek} 周 · ${dayLabel(state.todayDayOfWeek)} · " +
                    "${todaySessions.size} 节课",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (todaySessions.isEmpty()) {
                Text(
                    text = "今天没有课程，点击课表空格或右下角按钮添加。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        todaySessions,
                        key = { it.sessionId },
                    ) { session ->
                        val endPeriod = session.startPeriod + session.periodCount - 1
                        val endSlot = state.timeSlots.firstOrNull { it.period == endPeriod }
                        val finished = state.isCurrentWeek &&
                            endSlot != null &&
                            nowMinutes >= endSlot.endMinute
                        val description = buildString {
                            append(session.name)
                            append("，").append(dayLabel(session.dayOfWeek))
                            append(" ")
                            append(periodLabel(session.startPeriod, session.periodCount))
                            append("，")
                            append(
                                weekRangeLabel(
                                    session.startWeek,
                                    session.endWeek,
                                    session.parity,
                                ),
                            )
                            session.room?.takeIf { it.isNotBlank() }?.let {
                                append("，").append(it)
                            }
                            session.teacher?.takeIf { it.isNotBlank() }?.let {
                                append("，").append(it)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onSessionClick(session) }
                                .semantics(mergeDescendants = true) {
                                    contentDescription = description
                                    role = Role.Button
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (finished) {
                                            MaterialTheme.colorScheme.outline
                                        } else {
                                            courseColors(session.colorIndex).container
                                        },
                                    ),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (finished) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    textDecoration = if (finished) {
                                        TextDecoration.LineThrough
                                    } else {
                                        null
                                    },
                                )
                                Text(
                                    text = "${dayLabel(session.dayOfWeek)} " +
                                        periodLabel(session.startPeriod, session.periodCount),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (finished) {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                            session.room?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (finished) {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 96.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoTimetableState(
    modifier: Modifier = Modifier,
    onCreate: () -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("还没有课表", style = MaterialTheme.typography.titleMedium)
        Text(
            "创建一张课表后就可以添加课程了。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onCreate) { Text("新建课表") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WeekPickerDialog(
    currentWeek: Int,
    actualWeek: Int,
    totalWeeks: Int,
    onSelectWeek: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val weekCount = totalWeeks.coerceAtLeast(1)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("跳转到指定周") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = "当前第 $currentWeek 周，点击周次直接跳转",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    (1..weekCount).forEach { week ->
                        FilterChip(
                            selected = week == currentWeek,
                            onClick = {
                                onSelectWeek(week)
                                onDismiss()
                            },
                            label = { Text(week.toString()) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSelectWeek(actualWeek)
                    onDismiss()
                },
                enabled = actualWeek != currentWeek,
            ) {
                Text("回到本周")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TimetablePickerDialog(
    state: ScheduleUiState,
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择课表") },
        text = {
            Column {
                state.timetables.forEach { timetable ->
                    ListItem(
                        headlineContent = { Text(timetable.name) },
                        leadingContent = {
                            RadioButton(
                                selected = state.selectedTimetable?.id == timetable.id,
                                onClick = null,
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                        ),
                        modifier = Modifier.clickable { onSelect(timetable.id) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}

@Composable
internal fun CreateTimetableDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("新建课表") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("课表名称") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onCreate(name.trim()) },
                enabled = name.isNotBlank(),
            ) { Text("创建") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
internal fun RenameTimetableDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    title: String = "重命名课表",
    description: String? = null,
    confirmLabel: String = "保存",
    dismissLabel: String = "取消",
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                if (description != null) {
                    Text(description, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("课表名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onConfirm(name.trim()) },
                enabled = name.isNotBlank(),
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(dismissLabel) }
        },
    )
}

