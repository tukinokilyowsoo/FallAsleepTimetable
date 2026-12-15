package io.github.fallasleeptimetable.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.fallasleeptimetable.BuildConfig
import io.github.fallasleeptimetable.data.AppContainer
import io.github.fallasleeptimetable.data.CourseSearchRow
import io.github.fallasleeptimetable.data.CourseWithSessions
import io.github.fallasleeptimetable.data.TermEntity
import io.github.fallasleeptimetable.data.TimeSlotEntity
import io.github.fallasleeptimetable.data.TimetableEntity
import io.github.fallasleeptimetable.data.importer.CsvExporter
import io.github.fallasleeptimetable.data.importer.IcsExporter
import io.github.fallasleeptimetable.data.importer.TimetableExporter
import io.github.fallasleeptimetable.domain.CourseDraft
import io.github.fallasleeptimetable.domain.sessionActiveInWeek
import io.github.fallasleeptimetable.domain.weekNumberFor
import io.github.fallasleeptimetable.domain.weekStartFor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import io.github.fallasleeptimetable.widget.WidgetUpdater
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ScheduleUiState(
    val ready: Boolean = false,
    val term: TermEntity? = null,
    val timetables: List<TimetableEntity> = emptyList(),
    val selectedTimetable: TimetableEntity? = null,
    val courses: List<CourseWithSessions> = emptyList(),
    val timeSlots: List<TimeSlotEntity> = emptyList(),
    /** 当前课表每天的节数（随课表绑定）。 */
    val periodsPerDay: Int = 12,
    val currentWeek: Int = 1,
    val actualWeek: Int = 1,
    val isCurrentWeek: Boolean = true,
    val weekStart: LocalDate? = null,
    val todayDayOfWeek: Int = 1,
)

private data class BaseState(
    val term: TermEntity?,
    val tables: List<TimetableEntity>,
    val table: TimetableEntity?,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppContainer.repository(application)
    private val appContext = application.applicationContext
    private val prefs = application.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val selectedId = MutableStateFlow(
        prefs.getLong(KEY_SELECTED_TIMETABLE, -1L).takeIf { it > 0 },
    )
    private val weekOverride = MutableStateFlow<Int?>(null)

    private val base = combine(
        repository.term,
        repository.timetables,
        selectedId,
    ) { term, tables, selected ->
        BaseState(
            term = term,
            tables = tables,
            table = tables.firstOrNull { it.id == selected } ?: tables.firstOrNull(),
        )
    }

    val uiState: StateFlow<ScheduleUiState> = base.flatMapLatest { baseState ->
        val term = baseState.term
        val table = baseState.table
        when {
            term == null -> flowOf(ScheduleUiState())
            table == null -> flowOf(
                ScheduleUiState(
                    ready = true,
                    term = term,
                    timetables = baseState.tables,
                ),
            )

            else -> combine(
                repository.courses(table.id),
                repository.timeSlots(table.id),
                weekOverride,
            ) { courses, slots, override ->
                buildState(baseState, courses, slots, override)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScheduleUiState(),
    )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchResults = MutableStateFlow<List<CourseSearchRow>>(emptyList())
    val searchResults: StateFlow<List<CourseSearchRow>> = _searchResults

    private var searchJob: Job? = null

    fun consumeMessage() {
        _message.value = null
    }

    fun searchCourses(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        searchJob = viewModelScope.launch {
            delay(150)
            _searchResults.value = runCatching {
                repository.searchCourses(query)
            }.getOrDefault(emptyList())
        }
    }

    fun jumpToSearchResult(result: CourseSearchRow) {
        selectTimetable(result.timetableId)
        val term = uiState.value.term ?: return
        val actualWeek = uiState.value.actualWeek
        val week = if (
            sessionActiveInWeek(
                result.startWeek,
                result.endWeek,
                result.parity,
                actualWeek,
            )
        ) {
            actualWeek
        } else {
            (result.startWeek..result.endWeek).firstOrNull { week ->
                sessionActiveInWeek(result.startWeek, result.endWeek, result.parity, week)
            } ?: result.startWeek
        }
        weekOverride.value = week.coerceIn(1, term.totalWeeks)
    }

    fun exportTimetableJson(): String? {
        val state = uiState.value
        val table = state.selectedTimetable ?: return null
        val term = state.term ?: return null
        return TimetableExporter.buildJson(term, table, state.courses, state.timeSlots)
    }

    fun exportTimetableIcs(): String? {
        val state = uiState.value
        val table = state.selectedTimetable ?: return null
        val term = state.term ?: return null
        if (state.courses.isEmpty()) return null
        return IcsExporter.build(
            term = term,
            timetableName = table.name,
            courses = state.courses,
            timeSlots = state.timeSlots,
        )
    }

    fun exportTimetableCsv(): String? {
        val state = uiState.value
        if (state.selectedTimetable == null || state.courses.isEmpty()) return null
        return CsvExporter.build(state.courses)
    }

    fun importTimetableText(
        text: String,
        applySettings: Boolean = false,
        onResult: ((String) -> Unit)? = null,
    ) {
        fun report(message: String) {
            if (onResult != null) {
                onResult(message)
            } else {
                _message.value = message
            }
        }

        val term = uiState.value.term
        if (term == null) {
            report("还没有学期，无法导入")
            return
        }
        val sourceId = uiState.value.selectedTimetable?.id
        viewModelScope.launch {
            runCatching {
                repository.importTimetableFromText(term.id, sourceId, text, applySettings)
            }
                .onSuccess { result ->
                    selectTimetable(result.timetableId)
                    weekOverride.value = null
                    report(
                        buildString {
                            append("已导入 ").append(result.courseCount).append(" 门课程")
                            if (applySettings) append("，并恢复学期设置与节次时间")
                        },
                    )
                    WidgetUpdater.updateAll(appContext)
                }
                .onFailure { error ->
                    report("导入失败：${error.message ?: "文件格式不支持"}")
                }
        }
    }

    init {
        viewModelScope.launch {
            repository.ensureSeed(debugSample = BuildConfig.DEBUG)
            val tables = repository.timetables.first()
            if (selectedId.value == null || tables.none { it.id == selectedId.value }) {
                selectedId.value = tables.firstOrNull()?.id
            }
            WidgetUpdater.updateAll(appContext)
        }
    }

    fun selectTimetable(id: Long) {
        selectedId.value = id
        prefs.edit().putLong(KEY_SELECTED_TIMETABLE, id).apply()
    }

    fun previousWeek() {
        val state = uiState.value
        val totalWeeks = state.term?.totalWeeks ?: return
        goToWeek(currentWeekTarget(state, totalWeeks) - 1, state, totalWeeks)
    }

    fun nextWeek() {
        val state = uiState.value
        val totalWeeks = state.term?.totalWeeks ?: return
        goToWeek(currentWeekTarget(state, totalWeeks) + 1, state, totalWeeks)
    }

    fun jumpToCurrentWeek() {
        weekOverride.value = null
    }

    /** 跳转到指定周；按钮、周次选择器以及后续横滑手势都复用这一套周状态。 */
    fun jumpToWeek(week: Int) {
        val state = uiState.value
        val totalWeeks = state.term?.totalWeeks ?: return
        goToWeek(week, state, totalWeeks)
    }

    /**
     * 连续点击时 [uiState] 可能还没跟上上一次设置，因此以同步的 [weekOverride] 作为最新目标；
     * 回到当前周时清掉 override，让课表继续跟随真实周次。
     */
    private fun currentWeekTarget(state: ScheduleUiState, totalWeeks: Int): Int =
        (weekOverride.value ?: state.actualWeek).coerceIn(1, totalWeeks)

    private fun goToWeek(week: Int, state: ScheduleUiState, totalWeeks: Int) {
        val target = week.coerceIn(1, totalWeeks)
        weekOverride.value = target.takeUnless { it == state.actualWeek }
    }

    fun saveCourse(courseId: Long?, sessionId: Long?, draft: CourseDraft) {
        val table = uiState.value.selectedTimetable ?: return
        viewModelScope.launch {
            repository.saveCourse(table.id, courseId, sessionId, draft)
            WidgetUpdater.updateAll(appContext)
        }
    }

    fun deleteCourse(courseId: Long) {
        viewModelScope.launch {
            repository.deleteCourse(courseId)
            WidgetUpdater.updateAll(appContext)
        }
    }

    fun createTimetable(name: String) {
        val term = uiState.value.term ?: return
        val sourceId = uiState.value.selectedTimetable?.id
        viewModelScope.launch {
            val id = repository.createTimetable(term.id, name, sourceId)
            selectTimetable(id)
            WidgetUpdater.updateAll(appContext)
        }
    }

    fun renameTimetable(id: Long, name: String) {
        viewModelScope.launch {
            repository.renameTimetable(id, name)
            WidgetUpdater.updateAll(appContext)
        }
    }

    fun deleteTimetable(id: Long) {
        viewModelScope.launch {
            repository.deleteTimetable(id)
            val remaining = repository.timetables.first()
            val next = remaining.firstOrNull()?.id
            selectedId.value = next
            if (next != null) {
                prefs.edit().putLong(KEY_SELECTED_TIMETABLE, next).apply()
            } else {
                prefs.edit().remove(KEY_SELECTED_TIMETABLE).apply()
            }
            WidgetUpdater.updateAll(appContext)
        }
    }

    fun updateTerm(term: TermEntity) {
        viewModelScope.launch {
            repository.updateTerm(term)
            weekOverride.value = null
            WidgetUpdater.updateAll(appContext)
        }
    }

    fun timeSlots(timetableId: Long) = repository.timeSlots(timetableId)

    suspend fun loadTimeSlots(timetableId: Long) = repository.loadTimeSlots(timetableId)

    fun updateTimeSlots(
        timetableId: Long,
        periodsPerDay: Int,
        slots: List<Pair<Int, Int>>,
        applyGlobally: Boolean = false,
    ) {
        viewModelScope.launch {
            val outOfRange = repository.replaceTimeSlots(
                timetableId = timetableId,
                periodsPerDay = periodsPerDay,
                slots = slots,
                applyGlobally = applyGlobally,
            )
            if (outOfRange > 0) {
                _message.value = "上课时间已保存；有 $outOfRange 个课程超出新的节数，可能不会显示"
            }
            WidgetUpdater.updateAll(appContext)
        }
    }

    private fun buildState(
        baseState: BaseState,
        courses: List<CourseWithSessions>,
        slots: List<TimeSlotEntity>,
        override: Int?,
    ): ScheduleUiState {
        val term = requireNotNull(baseState.term)
        val start = LocalDate.ofEpochDay(term.startDateEpochDay)
        val today = LocalDate.now()
        val actualWeek = weekNumberFor(today, start, term.weekStartDay)
            .coerceIn(1, term.totalWeeks)
        val week = (override ?: actualWeek).coerceIn(1, term.totalWeeks)
        return ScheduleUiState(
            ready = true,
            term = term,
            timetables = baseState.tables,
            selectedTimetable = baseState.table,
            courses = courses,
            timeSlots = slots,
            periodsPerDay = baseState.table?.periodsPerDay?.coerceAtLeast(1)
                ?: slots.size.coerceAtLeast(1),
            currentWeek = week,
            actualWeek = actualWeek,
            isCurrentWeek = week == actualWeek,
            weekStart = weekStartFor(start, week, term.weekStartDay),
            todayDayOfWeek = today.dayOfWeek.value,
        )
    }

    private companion object {
        const val KEY_SELECTED_TIMETABLE = "selected_timetable"
    }
}
