package com.neverland.grindcore.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class SkillWithSubskills(
    @Embedded val skill: SkillEntity,
    @Relation(parentColumn = "id", entityColumn = "skillId")
    val subskills: List<SubskillEntity>
)

data class SkillVolume(
    val skillId: Long,
    val totalDurationSeconds: Long?,
    val totalScore: Double?
)

data class SubskillVolume(
    val subskillId: Long,
    val totalDurationSeconds: Long?,
    val totalScore: Double?
)
