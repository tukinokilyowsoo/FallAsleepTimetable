package io.github.fallasleeptimetable.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.fallasleeptimetable.BuildConfig
import io.github.fallasleeptimetable.R
import io.github.fallasleeptimetable.data.update.UpdateCheckResult
import io.github.fallasleeptimetable.data.update.UpdateChecker
import io.github.fallasleeptimetable.data.update.UpdateInfo
import io.github.fallasleeptimetable.data.update.UpdateSource
import io.github.fallasleeptimetable.ui.screens.CourseEditorDialog
import io.github.fallasleeptimetable.ui.screens.CreateTimetableDialog
import io.github.fallasleeptimetable.ui.screens.EduImportActivity
import io.github.fallasleeptimetable.ui.screens.EditorRequest
import io.github.fallasleeptimetable.ui.screens.ScheduleScreen
import io.github.fallasleeptimetable.ui.screens.SettingsScreen
import io.github.fallasleeptimetable.ui.screens.ShareExportSheet
import io.github.fallasleeptimetable.ui.screens.TimetablePickerDialog
import io.github.fallasleeptimetable.ui.screens.TodayScreen
import io.github.fallasleeptimetable.ui.screens.UpdateDialog
import kotlinx.coroutines.delay

/** 自动检查更新的最小间隔：6 小时。手动「检查更新」不受限制。 */
private const val AUTO_UPDATE_CHECK_INTERVAL_MS = 6 * 60 * 60 * 1000L

private enum class AppDestination(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Schedule(R.string.nav_schedule, Icons.Filled.DateRange),
    Today(R.string.nav_today, Icons.Filled.Home),
    Settings(R.string.nav_settings, Icons.Filled.Settings),
}

@Composable
fun FallAsleepApp(
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    customColorArgb: Long?,
    onCustomColorPicked: (Long) -> Unit,
    darkMode: String,
    onDarkModeChange: (String) -> Unit,
    showEndTime: Boolean,
    onShowEndTimeChange: (Boolean) -> Unit,
    onShowWelcome: () -> Unit,
    startEduImport: Boolean,
    onStartEduImportHandled: () -> Unit,
) {
    val scheduleViewModel: ScheduleViewModel = viewModel()
    val state by scheduleViewModel.uiState.collectAsStateWithLifecycle()
    val message by scheduleViewModel.message.collectAsStateWithLifecycle()

    var destination by rememberSaveable { mutableStateOf(AppDestination.Schedule) }
    // 动画结束后落定的目标页；今日 <-> 设置切换时据此隐藏下层课表，减少一层整页绘制。
    var settledDestination by remember { mutableStateOf(AppDestination.Schedule) }
    LaunchedEffect(destination) {
        if (destination != settledDestination) {
            delay(200)
            settledDestination = destination
        }
    }
    var fabExpanded by remember { mutableStateOf(false) }
    var editorRequest by remember { mutableStateOf<EditorRequest?>(null) }
    var showTimetablePicker by remember { mutableStateOf(false) }
    var showCreateTimetable by remember { mutableStateOf(false) }
    var eduMessage by remember { mutableStateOf<String?>(null) }
    var showEduUrlDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Pair<Long, String>?>(null) }
    // 课表页向下滚动时收起底部导航，向上滚或换周/换页时恢复。
    var bottomBarVisible by remember { mutableStateOf(true) }
    var backProgress by remember { mutableFloatStateOf(0f) }
    var showShareSheet by remember { mutableStateOf(false) }
    var shareMessage by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    var updateSnackbar by remember { mutableStateOf<UpdateInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(startEduImport, state.ready, state.term) {
        if (startEduImport && state.ready) {
            if (state.term == null) {
                eduMessage = "还没有学期，无法导入"
            } else {
                showEduUrlDialog = true
            }
            onStartEduImportHandled()
        }
    }

    // 预测式返回：在「今日/设置」时回到「课表」。
    // 手势过程中按进度位移、淡出当前页面，取消则自动回弹。
    PredictiveBackHandler(
        enabled = destination != AppDestination.Schedule,
    ) { progress ->
        var completed = false
        try {
            progress.collect { event ->
                backProgress = event.progress
            }
            completed = true
            destination = AppDestination.Schedule
        } finally {
            // 取消时立即回弹；完成时保留当前进度，让上层按滑开位置淡出，
            // 避免复位瞬间把页面弹回盖住课表造成闪烁。
            if (!completed) {
                backProgress = 0f
            }
        }
    }

    // 退出动画结束后再把预测进度归零。
    LaunchedEffect(destination) {
        if (destination == AppDestination.Schedule && backProgress > 0f) {
            delay(240)
            backProgress = 0f
        }
    }

    LaunchedEffect(destination, state.currentWeek, state.selectedTimetable?.id) {
        bottomBarVisible = true
    }

    val context = LocalContext.current
    val settingsPrefs = remember {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    }
    var eduUrlInput by remember {
        mutableStateOf(settingsPrefs.getString("edu_url", "") ?: "")
    }
    LaunchedEffect(showEduUrlDialog) {
        if (showEduUrlDialog) {
            eduUrlInput = settingsPrefs.getString("edu_url", "") ?: ""
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, settingsPrefs) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            if (!settingsPrefs.getBoolean("update_reminders", true)) {
                return@repeatOnLifecycle
            }
            val now = System.currentTimeMillis()
            val lastCheck = settingsPrefs.getLong("update_last_check_at", 0L)
            if (now - lastCheck < AUTO_UPDATE_CHECK_INTERVAL_MS) {
                return@repeatOnLifecycle
            }
            val source = UpdateSource.fromKey(settingsPrefs.getString("update_source", null))
            val includePrerelease = settingsPrefs.getBoolean("beta_plan", false)
            val result = runCatching {
                UpdateChecker.check(source, BuildConfig.VERSION_NAME, includePrerelease)
            }.getOrNull() ?: return@repeatOnLifecycle
            // 只有检查成功才记录时间，离线失败不会压住接下来 6 小时的重试。
            settingsPrefs.edit()
                .putLong("update_last_check_at", System.currentTimeMillis())
                .apply()
            if (result is UpdateCheckResult.Available) {
                updateSnackbar = result.info
            }
        }
    }

    LaunchedEffect(updateSnackbar, destination) {
        val info = updateSnackbar ?: return@LaunchedEffect
        if (destination != AppDestination.Schedule) return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = "发现新版本 ${info.tag}",
            actionLabel = "更新",
            withDismissAction = true,
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed) {
            showUpdateDialog = true
        }
        updateSnackbar = null
    }
    val eduImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val id = result.data?.getLongExtra(EduImportActivity.EXTRA_TIMETABLE_ID, -1L)
                ?: -1L
            if (id > 0) {
                scheduleViewModel.selectTimetable(id)
                val overwritten = result.data?.getBooleanExtra(
                    EduImportActivity.EXTRA_OVERWRITTEN,
                    false,
                ) ?: false
                if (!overwritten) {
                    val name = result.data
                        ?.getStringExtra(EduImportActivity.EXTRA_TIMETABLE_NAME)
                        ?.takeIf { it.isNotBlank() }
                        ?: "导入的课表"
                    renameTarget = id to name
                }
            }
        }
    }

    LaunchedEffect(destination, state.selectedTimetable?.id) {
        fabExpanded = false
    }

    val drawScheduleUnderlay = destination == AppDestination.Schedule ||
        settledDestination == AppDestination.Schedule ||
        backProgress > 0f

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 600.dp
        val fabBottomPadding by animateDpAsState(
            targetValue = when {
                !compact -> 16.dp
                bottomBarVisible -> 96.dp
                else -> 16.dp
            },
            label = "fabBottomPadding",
        )

        if (compact) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    AppContent(
                        destination = destination,
                        state = state,
                        viewModel = scheduleViewModel,
                        dynamicColor = dynamicColor,
                        onDynamicColorChange = onDynamicColorChange,
                        customColorArgb = customColorArgb,
                        onCustomColorPicked = onCustomColorPicked,
                        onEditRequest = { editorRequest = it },
                        onCreateTimetableRequest = { showCreateTimetable = true },
                        message = message,
                        onConsumeMessage = scheduleViewModel::consumeMessage,
                                                darkMode = darkMode,
                        onDarkModeChange = onDarkModeChange,
                        showEndTime = showEndTime,
                        onShowEndTimeChange = onShowEndTimeChange,
                        onShowWelcome = onShowWelcome,
                        onShareClick = { showShareSheet = true },
                        onOpenSchedule = { destination = AppDestination.Schedule },
                        drawScheduleUnderlay = drawScheduleUnderlay,
                        backProgress = backProgress,
                        onScheduleScroll = { scrollingDown ->
                            bottomBarVisible = !scrollingDown
                        },
                    )
                }
                AnimatedVisibility(
                    visible = bottomBarVisible,
                    enter = slideInVertically(initialOffsetY = { it }) +
                        expandVertically(expandFrom = Alignment.Bottom),
                    exit = slideOutVertically(targetOffsetY = { it }) +
                        shrinkVertically(shrinkTowards = Alignment.Bottom),
                ) {
                    val scheduleAccent = destination == AppDestination.Schedule
                    val navItemColors = if (scheduleAccent) {
                        NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            indicatorColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(
                                alpha = 0.16f,
                            ),
                            unselectedIconColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(
                                alpha = 0.72f,
                            ),
                            unselectedTextColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(
                                alpha = 0.72f,
                            ),
                        )
                    } else {
                        NavigationBarItemDefaults.colors()
                    }
                    NavigationBar(
                        containerColor = if (scheduleAccent) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            NavigationBarDefaults.containerColor
                        },
                        tonalElevation = if (scheduleAccent) {
                            0.dp
                        } else {
                            NavigationBarDefaults.Elevation
                        },
                    ) {
                        AppDestination.entries.forEach { item ->
                            NavigationBarItem(
                                selected = destination == item,
                                onClick = { destination = item },
                                icon = { Icon(item.icon, contentDescription = null) },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = navItemColors,
                            )
                        }
                    }
                }
            }
        } else {
            val railAccent = destination == AppDestination.Schedule
            val railItemColors = if (railAccent) {
                NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    indicatorColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(
                        alpha = 0.16f,
                    ),
                    unselectedIconColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(
                        alpha = 0.72f,
                    ),
                    unselectedTextColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(
                        alpha = 0.72f,
                    ),
                )
            } else {
                NavigationRailItemDefaults.colors()
            }
            Row(modifier = Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier
                        .width(80.dp)
                        .fillMaxHeight(),
                    color = if (railAccent) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    contentColor = if (railAccent) {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                ) {
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        AppDestination.entries.forEach { item ->
                            NavigationRailItem(
                                selected = destination == item,
                                onClick = { destination = item },
                                icon = { Icon(item.icon, contentDescription = null) },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = railItemColors,
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AppContent(
                        destination = destination,
                        state = state,
                        viewModel = scheduleViewModel,
                        dynamicColor = dynamicColor,
                        onDynamicColorChange = onDynamicColorChange,
                        customColorArgb = customColorArgb,
                        onCustomColorPicked = onCustomColorPicked,
                        onEditRequest = { editorRequest = it },
                        onCreateTimetableRequest = { showCreateTimetable = true },
                        message = message,
                        onConsumeMessage = scheduleViewModel::consumeMessage,
                                                darkMode = darkMode,
                        onDarkModeChange = onDarkModeChange,
                        showEndTime = showEndTime,
                        onShowEndTimeChange = onShowEndTimeChange,
                        onShowWelcome = onShowWelcome,
                        onShareClick = { showShareSheet = true },
                        onOpenSchedule = { destination = AppDestination.Schedule },
                        drawScheduleUnderlay = drawScheduleUnderlay,
                        backProgress = backProgress,
                        onScheduleScroll = { scrollingDown ->
                            bottomBarVisible = !scrollingDown
                        },
                    )
                }
            }
        }

        if (destination == AppDestination.Schedule &&
            state.selectedTimetable != null
        ) {
            if (fabExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { fabExpanded = false },
                )
            }

            ScheduleFab(
                expanded = fabExpanded,
                onToggle = { fabExpanded = !fabExpanded },
                onAddCourse = {
                    fabExpanded = false
                    state.term?.let { term ->
                        editorRequest = EditorRequest(
                            dayOfWeek = 1,
                            startPeriod = 1,
                            periodCount = 2,
                            startWeek = 1,
                            endWeek = term.totalWeeks,
                            colorIndex = state.courses.size % 6,
                        )
                    }
                },
                onEduImport = {
                    fabExpanded = false
                    if (state.term == null) {
                        eduMessage = "还没有学期，无法导入"
                    } else {
                        showEduUrlDialog = true
                    }
                },
                onSwitchTimetable = {
                    fabExpanded = false
                    showTimetablePicker = true
                },
                onCreateTimetable = {
                    fabExpanded = false
                    showCreateTimetable = true
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 16.dp, bottom = fabBottomPadding),
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = when {
                        destination == AppDestination.Schedule && compact -> 168.dp
                        destination == AppDestination.Schedule -> 88.dp
                        compact -> 88.dp
                        else -> 16.dp
                    },
                ),
        )
    }

    editorRequest?.let { request ->
        state.term?.let { term ->
            CourseEditorDialog(
                request = request,
                term = term.copy(periodsPerDay = state.periodsPerDay),
                onDismiss = { editorRequest = null },
                onSave = { draft ->
                    scheduleViewModel.saveCourse(request.courseId, request.sessionId, draft)
                    editorRequest = null
                },
            )
        }
    }

    if (showTimetablePicker) {
        TimetablePickerDialog(
            state = state,
            onDismiss = { showTimetablePicker = false },
            onSelect = { id ->
                scheduleViewModel.selectTimetable(id)
                showTimetablePicker = false
            },
        )
    }

    if (showCreateTimetable) {
        CreateTimetableDialog(
            onDismiss = { showCreateTimetable = false },
            onCreate = { name ->
                scheduleViewModel.createTimetable(name)
                showCreateTimetable = false
            },
        )
    }

    if (showEduUrlDialog) {
        AlertDialog(
            onDismissRequest = { showEduUrlDialog = false },
            title = { Text("从教务系统导入") },
            text = {
                Column {
                    OutlinedTextField(
                        value = eduUrlInput,
                        onValueChange = { eduUrlInput = it },
                        label = { Text("教务网址") },
                        placeholder = { Text("https://jwgl.example.edu.cn") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "打开后在内嵌浏览器里手动登录，再点右上角「抓取本页」。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val raw = eduUrlInput.trim()
                        if (raw.isEmpty()) {
                            eduMessage = "请输入教务网址"
                        } else {
                            val normalized = if (
                                raw.startsWith("http://") || raw.startsWith("https://")
                            ) {
                                raw
                            } else {
                                "http://$raw"
                            }
                            eduUrlInput = normalized
                            settingsPrefs.edit().putString("edu_url", normalized).apply()
                            showEduUrlDialog = false
                            state.term?.let { term ->
                                eduImportLauncher.launch(
                                    Intent(context, EduImportActivity::class.java)
                                        .putExtra(EduImportActivity.EXTRA_TERM_ID, term.id)
                                        .putExtra(
                                            EduImportActivity.EXTRA_CURRENT_TIMETABLE_ID,
                                            state.selectedTimetable?.id ?: -1L,
                                        )
                                        .putExtra(
                                            EduImportActivity.EXTRA_CURRENT_TIMETABLE_NAME,
                                            state.selectedTimetable?.name,
                                        )
                                        .putExtra(EduImportActivity.EXTRA_URL, normalized),
                                )
                            }
                        }
                    },
                    enabled = eduUrlInput.isNotBlank(),
                ) { Text("打开") }
            },
            dismissButton = {
                TextButton(onClick = { showEduUrlDialog = false }) { Text("取消") }
            },
        )
    }

    renameTarget?.let { (timetableId, initialName) ->
        var nameInput by remember(timetableId) { mutableStateOf(initialName) }

        AlertDialog(
            onDismissRequest = {
                renameTarget = null
                eduMessage = "已从教务系统导入"
            },
            title = { Text("课表已导入") },
            text = {
                Column {
                    Text("给新课表起个名字：", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("课表名称") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = nameInput.trim()
                        if (name.isNotEmpty()) {
                            scheduleViewModel.renameTimetable(timetableId, name)
                        }
                        renameTarget = null
                        eduMessage = "已从教务系统导入"
                    },
                    enabled = nameInput.isNotBlank(),
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        renameTarget = null
                        eduMessage = "已从教务系统导入"
                    },
                ) { Text("稍后") }
            },
        )
    }

    eduMessage?.let { text ->
        AlertDialog(
            onDismissRequest = { eduMessage = null },
            title = { Text("提示") },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = { eduMessage = null }) { Text("好") }
            },
        )
    }

    if (showShareSheet) {
        ShareExportSheet(
            state = state,
            viewModel = scheduleViewModel,
            onDismiss = { showShareSheet = false },
            onMessage = { shareMessage = it },
        )
    }

    shareMessage?.let { text ->
        AlertDialog(
            onDismissRequest = { shareMessage = null },
            title = { Text("提示") },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = { shareMessage = null }) { Text("好") }
            },
        )
    }

    if (showUpdateDialog) {
        UpdateDialog(
            currentVersion = BuildConfig.VERSION_NAME,
            onDismiss = { showUpdateDialog = false },
        )
    }
}
@Composable
private fun AppContent(
    destination: AppDestination,
    state: ScheduleUiState,
    viewModel: ScheduleViewModel,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    customColorArgb: Long?,
    onCustomColorPicked: (Long) -> Unit,
    onEditRequest: (EditorRequest) -> Unit,
    onCreateTimetableRequest: () -> Unit,
    message: String?,
    onConsumeMessage: () -> Unit,
    darkMode: String,
    onDarkModeChange: (String) -> Unit,
    showEndTime: Boolean,
    onShowEndTimeChange: (Boolean) -> Unit,
    onShowWelcome: () -> Unit,
    onShareClick: () -> Unit,
    onOpenSchedule: () -> Unit,
    drawScheduleUnderlay: Boolean,
    backProgress: Float,
    onScheduleScroll: (Boolean) -> Unit,
) {
    val scheduleContent: @Composable () -> Unit = {
        ScheduleScreen(
            state = state,
            onPrevWeek = viewModel::previousWeek,
            onNextWeek = viewModel::nextWeek,
            onJumpToCurrentWeek = viewModel::jumpToCurrentWeek,
            onJumpToWeek = viewModel::jumpToWeek,
            showEndTime = showEndTime,
            onDeleteCourse = viewModel::deleteCourse,
            onEditRequest = onEditRequest,
            onCreateTimetableRequest = onCreateTimetableRequest,
            onShareClick = onShareClick,
            onScheduleScroll = onScheduleScroll,
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 课表垫在最下层；预测式返回和从课表进入子页时需要绘制，
        // 今日 <-> 设置互切时子页完全盖住课表，跳过绘制以减少一层整页内容。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    if (drawScheduleUnderlay) drawContent()
                }
                .then(
                    if (destination == AppDestination.Schedule) {
                        Modifier
                    } else {
                        Modifier.clearAndSetSemantics {}
                    },
                ),
        ) {
            scheduleContent()
        }

        AnimatedContent(
            targetState = destination,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
            },
            label = "destination",
        ) { dest ->
            if (dest != AppDestination.Schedule) {
                val overlayModifier = if (backProgress > 0f) {
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = backProgress * size.width * 0.25f
                            alpha = 1f - backProgress * 0.15f
                        }
                } else {
                    Modifier.fillMaxSize()
                }
                Box(modifier = overlayModifier) {
                    when (dest) {
                        AppDestination.Today -> TodayScreen(
                            state = state,
                            onOpenSchedule = onOpenSchedule,
                        )
                        AppDestination.Settings -> SettingsScreen(
                            state = state,
                            dynamicColor = dynamicColor,
                            onDynamicColorChange = onDynamicColorChange,
                            customColorArgb = customColorArgb,
                            onCustomColorPicked = onCustomColorPicked,
                                                            darkMode = darkMode,
                            onDarkModeChange = onDarkModeChange,
                            showEndTime = showEndTime,
                            onShowEndTimeChange = onShowEndTimeChange,
                            onShowWelcome = onShowWelcome,
                            onUpdateTerm = viewModel::updateTerm,
                            onUpdateTimeSlots = viewModel::updateTimeSlots,
                            onLoadTimeSlots = viewModel::loadTimeSlots,
                            onSelectTimetable = viewModel::selectTimetable,
                            onCreateTimetable = viewModel::createTimetable,
                            onDeleteTimetable = viewModel::deleteTimetable,
                            onRenameTimetable = viewModel::renameTimetable,
                            onExportIcs = viewModel::exportTimetableIcs,
                            message = message,
                            onConsumeMessage = onConsumeMessage,
                        )
                        AppDestination.Schedule -> Unit
                    }
                }
            }
        }
    }
}
