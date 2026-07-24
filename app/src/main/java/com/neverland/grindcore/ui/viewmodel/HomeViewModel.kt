package com.neverland.grindcore.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neverland.grindcore.data.repository.SettingsRepository
import com.neverland.grindcore.data.repository.SkillRepository
import com.neverland.grindcore.domain.GlobalSettings
import com.neverland.grindcore.domain.Skill
import com.neverland.grindcore.domain.SortDirection
import com.neverland.grindcore.domain.SortMode
import com.neverland.grindcore.domain.Subskill
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val skills: List<Skill> = emptyList(),
    val settings: GlobalSettings = GlobalSettings()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val skillRepository: SkillRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = combine(
        skillRepository.observeSkills(),
        settingsRepository.settings
    ) { skills, settings ->
        HomeUiState(skills = skills.sorted(settings), settings = settings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun setSortMode(mode: SortMode) {
        viewModelScope.launch { settingsRepository.setSortMode(mode) }
    }

    fun toggleSortDirection() {
        val next = if (uiState.value.settings.sortDirection == SortDirection.Ascending) {
            SortDirection.Descending
        } else {
            SortDirection.Ascending
        }
        viewModelScope.launch { settingsRepository.setSortDirection(next) }
    }

    fun addSubskill(skill: Skill) {
        viewModelScope.launch {
            skillRepository.saveSubskill(
                Subskill(
                    skillId = skill.id,
                    title = "New subskill",
                    manualOrder = skill.subskills.size
                )
            )
        }
    }

    fun saveSubskill(subskill: Subskill) {
        viewModelScope.launch { skillRepository.saveSubskill(subskill) }
    }

    fun deleteSubskill(subskill: Subskill) {
        viewModelScope.launch { skillRepository.deleteSubskill(subskill) }
    }

    fun deleteSkill(skill: Skill) {
        viewModelScope.launch { skillRepository.deleteSkill(skill) }
    }

    private fun List<Skill>.sorted(settings: GlobalSettings): List<Skill> {
        val sorted = when (settings.sortMode) {
            SortMode.LastUsed -> sortedBy { it.lastUsedAt ?: it.createdAt }
            SortMode.Alphabetical -> sortedBy { it.title.lowercase() }
            SortMode.Manual -> sortedBy { it.manualOrder }
        }
        return if (settings.sortDirection == SortDirection.Ascending) sorted else sorted.reversed()
    }
}
