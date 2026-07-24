package com.neverland.grindcore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.neverland.grindcore.data.repository.SessionRepository
import com.neverland.grindcore.domain.PracticeSession
import com.neverland.grindcore.domain.Skill
import com.neverland.grindcore.domain.Subskill
import com.neverland.grindcore.focus.FocusController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import kotlin.math.max

data class ActivePracticeUiState(
    val skill: Skill? = null,
    val subskill: Subskill? = null,
    val startedAt: Instant? = null,
    val elapsedSeconds: Long = 0,
    val finishing: Boolean = false,
    val finishingFromNotification: Boolean = false,
    val score: Double = 0.0,
    val notes: String = "",
    val satisfaction: Int? = null
)

@HiltViewModel
class PracticeViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val focusController: FocusController
) : ViewModel() {
    private val mutableState = MutableStateFlow(ActivePracticeUiState())
    val state: StateFlow<ActivePracticeUiState> = mutableState
    private var timerJob: Job? = null

    fun start(skill: Skill, subskill: Subskill?) {
        if (mutableState.value.skill != null) return
        val title = subskill?.title ?: skill.title
        val startedAt = Instant.now()
        mutableState.value = ActivePracticeUiState(
            skill = skill,
            subskill = subskill,
            startedAt = startedAt,
            score = skill.focusSettings.scoreMin
        )
        timerJob = viewModelScope.launch {
            runCatching {
                focusController.start(skill.id, title, skill.focusSettings.blockingLevel, skill.focusSettings.selectedPackages, startedAt.toEpochMilli())
            }.onFailure {
                Log.w("PracticeViewModel", "Focus service could not start; continuing session without system-level blocking.", it)
            }
            while (true) {
                delay(1000)
                val current = mutableState.value
                if (!current.finishing) {
                    mutableState.value = current.copy(elapsedSeconds = current.elapsedSeconds + 1)
                }
            }
        }
    }

    fun requestFinish(fromNotification: Boolean = false) {
        mutableState.value = mutableState.value.copy(
            finishing = true,
            finishingFromNotification = fromNotification
        )
    }

    fun resumePractice() {
        mutableState.value = mutableState.value.copy(finishing = false, finishingFromNotification = false)
    }

    fun setScore(value: Double) {
        val current = mutableState.value
        if (current.skill != null) {
            mutableState.value = current.copy(score = value)
        }
    }

    fun setNotes(value: String) {
        mutableState.value = mutableState.value.copy(notes = value)
    }

    fun setSatisfaction(value: Int) {
        mutableState.value = mutableState.value.copy(satisfaction = value)
    }

    fun finish() {
        val current = mutableState.value
        val skill = current.skill ?: return
        val startedAt = current.startedAt ?: Instant.now()
        mutableState.value = ActivePracticeUiState()
        viewModelScope.launch {
            timerJob?.cancel()
            val endedAt = Instant.now()
            val duration = max(1L, current.elapsedSeconds)
            sessionRepository.recordSession(
                PracticeSession(
                    skillId = skill.id,
                    subskillId = current.subskill?.id,
                    skillTitleSnapshot = skill.title,
                    subskillTitleSnapshot = current.subskill?.title,
                    colorSnapshot = skill.color,
                    startedAt = startedAt,
                    endedAt = endedAt,
                    durationSeconds = duration,
                    score = if (skill.focusSettings.allowScore) current.score else null,
                    notes = current.notes.takeIf { it.isNotBlank() },
                    satisfaction = current.satisfaction
                )
            )
            runCatching { focusController.stop() }
        }
    }

    fun cancel() {
        mutableState.value = ActivePracticeUiState()
        viewModelScope.launch {
            timerJob?.cancel()
            runCatching { focusController.stop() }
        }
    }
}
