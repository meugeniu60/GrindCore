package com.neverland.grindcore.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neverland.grindcore.data.repository.SessionRepository
import com.neverland.grindcore.data.repository.SkillRepository
import com.neverland.grindcore.domain.PracticeSession
import com.neverland.grindcore.domain.Skill
import com.neverland.grindcore.domain.StoryMetric
import com.neverland.grindcore.domain.Subskill
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

data class HistoryUiState(
    val skill: Skill? = null,
    val subskill: Subskill? = null,
    val sessions: List<PracticeSession> = emptyList(),
    val metric: StoryMetric = StoryMetric.Duration
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val skillRepository: SkillRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {
    private val skillId = savedStateHandle.get<Long>("skillId") ?: 0L
    private val subskillId = savedStateHandle.get<Long>("subskillId") ?: 0L
    private val metric = MutableStateFlow(StoryMetric.Duration)

    val uiState: StateFlow<HistoryUiState> = combine(
        if (skillId == 0L) flowOf(null) else skillRepository.observeSkill(skillId),
        sessionRepository.observeSessions(skillId.takeIf { it != 0L }, subskillId.takeIf { it != 0L }),
        metric
    ) { skill, sessions, metric ->
        HistoryUiState(skill, skill?.subskills?.firstOrNull { it.id == subskillId }, sessions, metric)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun setMetric(value: StoryMetric) {
        metric.value = value
    }

    fun addManualEntry(skill: Skill, subskill: Subskill?, durationSeconds: Long, score: Double?, notes: String?, satisfaction: Int?) {
        viewModelScope.launch {
            val now = Instant.now()
            sessionRepository.recordSession(
                PracticeSession(
                    skillId = skill.id,
                    subskillId = subskill?.id,
                    skillTitleSnapshot = skill.title,
                    subskillTitleSnapshot = subskill?.title,
                    colorSnapshot = skill.color,
                    startedAt = now.minusSeconds(durationSeconds),
                    endedAt = now,
                    durationSeconds = durationSeconds.coerceAtLeast(1),
                    score = score,
                    notes = notes,
                    satisfaction = satisfaction
                )
            )
        }
    }
}
