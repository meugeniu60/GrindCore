package com.neverland.grindcore.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neverland.grindcore.data.repository.AppRepository
import com.neverland.grindcore.data.repository.SkillRepository
import com.neverland.grindcore.domain.BlockingLevel
import com.neverland.grindcore.domain.FocusSettings
import com.neverland.grindcore.domain.InstalledApp
import com.neverland.grindcore.domain.PulseMode
import com.neverland.grindcore.domain.Skill
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import javax.inject.Inject

data class SkillDraft(
    val id: Long = 0,
    val title: String = "",
    val color: Long = 0xFF2ED3FF,
    val pulseMode: PulseMode = PulseMode.Breathe,
    val focusSettings: FocusSettings = FocusSettings(),
    val createdAt: Instant = Instant.now()
)

data class EditSkillUiState(
    val draft: SkillDraft = SkillDraft(),
    val installedApps: List<InstalledApp> = emptyList(),
    val saved: Boolean = false
)

@HiltViewModel
class EditSkillViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val skillRepository: SkillRepository,
    appRepository: AppRepository
) : ViewModel() {
    private val skillId = savedStateHandle.get<Long>("skillId") ?: 0L
    private val draft = MutableStateFlow(SkillDraft(id = skillId))
    private val saved = MutableStateFlow(false)
    private val apps = MutableStateFlow<List<InstalledApp>>(emptyList())

    val uiState: StateFlow<EditSkillUiState> = combine(draft, apps, saved) { draft, apps, saved ->
        EditSkillUiState(draft, apps, saved)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EditSkillUiState())

    init {
        viewModelScope.launch {
            apps.value = withContext(Dispatchers.IO) {
                appRepository.launcherApps()
            }
        }

        if (skillId != 0L) {
            viewModelScope.launch {
                skillRepository.observeSkill(skillId).filterNotNull().collect { skill ->
                    draft.value = SkillDraft(
                        id = skill.id,
                        title = skill.title,
                        color = skill.color,
                        pulseMode = skill.pulseMode,
                        focusSettings = skill.focusSettings,
                        createdAt = skill.createdAt
                    )
                }
            }
        }
    }

    fun updateTitle(value: String) = update { it.copy(title = value) }
    fun updateColor(value: Long) = update { it.copy(color = value) }
    fun updatePulse(value: PulseMode) = update { it.copy(pulseMode = value) }
    fun updateFocus(value: FocusSettings) = update { it.copy(focusSettings = value) }

    fun save() {
        viewModelScope.launch {
            val current = draft.value
            skillRepository.saveSkill(
                Skill(
                    id = current.id,
                    title = current.title.ifBlank { "Untitled skill" },
                    color = current.color,
                    pulseMode = current.pulseMode,
                    focusSettings = current.focusSettings,
                    createdAt = current.createdAt
                )
            )
            saved.value = true
        }
    }

    private fun update(block: (SkillDraft) -> SkillDraft) {
        draft.value = block(draft.value)
    }
}
