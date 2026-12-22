package com.rooted.app.feature.academics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.domain.model.PlanDay
import com.rooted.app.domain.model.PlanItem
import com.rooted.app.domain.model.Topic
import com.rooted.app.domain.repository.AcademicRepository
import com.rooted.app.domain.util.AcademicProgressCalculator
import com.rooted.app.domain.util.AcademicProgressSummary
import com.rooted.app.domain.util.ClockProvider
import com.rooted.app.domain.util.ProgressCount
import com.rooted.app.domain.util.TopicLinkKind
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PendingTopicPrompt(
    val kind: TopicLinkKind,
    val topics: List<Topic>
)

data class AcademicsUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val currentTime: LocalTime = LocalTime.now(),
    val minDate: LocalDate = LocalDate.of(2026, 12, 21),
    val maxDate: LocalDate = LocalDate.of(2027, 1, 17),
    val examsBegin: LocalDate = LocalDate.of(2027, 1, 18),
    val daysToExams: Long = 28,
    val isToday: Boolean = true,
    val dayPlan: PlanDay? = null,
    val checks: Map<String, Boolean> = emptyMap(),
    val allTopics: List<Topic> = emptyList(),
    val progress: AcademicProgressSummary = AcademicProgressSummary(
        units = emptyList(),
        overallRead = ProgressCount(0, 0),
        overallRecalled = ProgressCount(0, 0),
        overallPractised = ProgressCount(0, 0)
    ),
    val pendingTopicPrompt: PendingTopicPrompt? = null
)

class AcademicsViewModel(
    private val academicRepository: AcademicRepository,
    private val clockProvider: ClockProvider
) : ViewModel() {

    private val selectedDate = MutableStateFlow<LocalDate?>(null)
    private val refreshTrigger = MutableStateFlow(0L)
    private val pendingTopicPrompt = MutableStateFlow<PendingTopicPrompt?>(null)

    val uiState: StateFlow<AcademicsUiState> = combine(
        flow { emit(runCatching { academicRepository.plan() }.getOrNull()) },
        academicRepository.observeChecks(),
        selectedDate,
        refreshTrigger,
        pendingTopicPrompt
    ) { plan, checks, userSelectedDate, _, prompt ->
        val today = clockProvider.today()
        val nowTime = LocalTime.now()
        val minDate = plan?.days?.minOfOrNull { it.date } ?: LocalDate.of(2026, 12, 21)
        val maxDate = plan?.days?.maxOfOrNull { it.date } ?: LocalDate.of(2027, 1, 17)
        val examsBegin = plan?.examsBegin ?: LocalDate.of(2027, 1, 18)

        val activeDate = (userSelectedDate ?: today).let { date ->
            if (date < minDate) minDate else if (date > maxDate) maxDate else date
        }

        val daysToExams = ChronoUnit.DAYS.between(activeDate, examsBegin).coerceAtLeast(0)
        val dayPlan = plan?.days?.find { it.date == activeDate }
        val units = plan?.units.orEmpty()
        val topics = plan?.topics.orEmpty()

        AcademicsUiState(
            selectedDate = activeDate,
            currentTime = nowTime,
            minDate = minDate,
            maxDate = maxDate,
            examsBegin = examsBegin,
            daysToExams = daysToExams,
            isToday = (activeDate == today),
            dayPlan = dayPlan,
            checks = checks,
            allTopics = topics,
            progress = AcademicProgressCalculator.calculate(units, topics, checks),
            pendingTopicPrompt = prompt
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AcademicsUiState())

    fun selectPreviousDay() {
        val current = uiState.value.selectedDate
        if (current > uiState.value.minDate) {
            selectedDate.value = current.minusDays(1)
        }
    }

    fun selectNextDay() {
        val current = uiState.value.selectedDate
        if (current < uiState.value.maxDate) {
            selectedDate.value = current.plusDays(1)
        }
    }

    fun selectToday() {
        selectedDate.value = clockProvider.today()
    }

    fun toggleItem(item: PlanItem, currentDone: Boolean) {
        val markingDone = !currentDone
        viewModelScope.launch {
            academicRepository.setDone(item.id, markingDone)
            if (markingDone) {
                val state = uiState.value
                val linked = AcademicProgressCalculator.linkedTopicsForItem(
                    item = item,
                    dayDate = state.selectedDate,
                    topics = state.allTopics
                )
                if (linked != null) {
                    val unmarked = linked.topics.filter { topic ->
                        val tickId = AcademicProgressCalculator.topicTickId(topic.id, linked.kind)
                        state.checks[tickId] != true
                    }
                    if (unmarked.isNotEmpty()) {
                        pendingTopicPrompt.value = PendingTopicPrompt(
                            kind = linked.kind,
                            topics = unmarked
                        )
                    }
                }
            }
        }
    }

    fun markPendingTopics(selectedTopicIds: Set<String>) {
        val prompt = pendingTopicPrompt.value ?: return
        pendingTopicPrompt.value = null
        if (selectedTopicIds.isEmpty()) return
        viewModelScope.launch {
            selectedTopicIds.forEach { topicId ->
                val tickId = AcademicProgressCalculator.topicTickId(topicId, prompt.kind)
                academicRepository.setDone(tickId, true)
            }
        }
    }

    fun dismissTopicPrompt() {
        pendingTopicPrompt.value = null
    }

    fun refresh() {
        refreshTrigger.value = System.currentTimeMillis()
    }

    companion object {
        fun provideFactory(
            academicRepository: AcademicRepository,
            clockProvider: ClockProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = AcademicsViewModel(
                academicRepository, clockProvider
            ) as T
        }
    }
}
