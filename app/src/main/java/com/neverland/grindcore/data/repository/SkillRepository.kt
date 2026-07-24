package com.neverland.grindcore.data.repository

import com.neverland.grindcore.data.local.GrindCoreDao
import com.neverland.grindcore.data.local.toDomain
import com.neverland.grindcore.data.local.toEntity
import com.neverland.grindcore.domain.Reminder
import com.neverland.grindcore.domain.Skill
import com.neverland.grindcore.domain.Subskill
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SkillRepository @Inject constructor(
    private val dao: GrindCoreDao
) {
    fun observeSkills(): Flow<List<Skill>> = combine(
        dao.observeSkillsWithSubskills(),
        dao.observeSkillVolumes(),
        dao.observeSubskillVolumes()
    ) { skills, volumes, subskillVolumes ->
        val volumeBySkill = volumes.associateBy { it.skillId }
        val volumeBySubskill = subskillVolumes.associateBy { it.subskillId }
        skills.map { it.toDomain(volumeBySkill[it.skill.id], volumeBySubskill) }
    }

    fun observeSkill(id: Long): Flow<Skill?> = combine(
        dao.observeSkill(id),
        dao.observeSkillVolumes(),
        dao.observeSubskillVolumes()
    ) { skill, volumes, subskillVolumes ->
        skill?.toDomain(
            volumes.firstOrNull { it.skillId == id },
            subskillVolumes.associateBy { it.subskillId }
        )
    }

    suspend fun saveSkill(skill: Skill): Long {
        return if (skill.id == 0L) dao.insertSkill(skill.toEntity()) else {
            dao.updateSkill(skill.toEntity())
            skill.id
        }
    }

    suspend fun saveSubskill(subskill: Subskill): Long {
        return if (subskill.id == 0L) dao.insertSubskill(subskill.toEntity()) else {
            dao.updateSubskill(subskill.toEntity())
            subskill.id
        }
    }

    suspend fun getSubskill(id: Long): Subskill? = dao.getSubskill(id)?.toDomain()

    suspend fun deleteSubskill(subskill: Subskill) {
        dao.deleteSubskill(subskill.toEntity())
    }

    suspend fun deleteSkill(skill: Skill) {
        dao.softDeleteSkill(skill.id, System.currentTimeMillis())
    }

    suspend fun replaceReminders(subskillId: Long, reminders: List<Reminder>) {
        dao.deleteRemindersForSubskill(subskillId)
        reminders.forEach { dao.insertReminder(it.copy(subskillId = subskillId).toEntity()) }
    }
}
