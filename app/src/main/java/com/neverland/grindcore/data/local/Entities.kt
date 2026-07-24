package com.neverland.grindcore.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.neverland.grindcore.domain.BlockingLevel
import com.neverland.grindcore.domain.PulseMode

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val colorArgb: Long,
    val manualOrder: Int,
    val pulseMode: PulseMode,
    val askOpinion: Boolean,
    val opinionQuestion: String,
    val opinionAnswers: String,
    val allowNotes: Boolean,
    val allowScore: Boolean,
    val scoreMin: Double,
    val scoreMax: Double,
    val scorePrecision: Int,
    val blockingLevel: BlockingLevel,
    val selectedPackages: String,
    val createdAtEpochMs: Long,
    val lastUsedAtEpochMs: Long?,
    val deletedAtEpochMs: Long? = null
)

@Entity(
    tableName = "subskills",
    foreignKeys = [
        ForeignKey(
            entity = SkillEntity::class,
            parentColumns = ["id"],
            childColumns = ["skillId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("skillId")]
)
data class SubskillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val skillId: Long,
    val title: String,
    val manualOrder: Int,
    val deadlineAtEpochMs: Long?,
    val expiredAcknowledged: Boolean
)

@Entity(
    tableName = "practice_sessions",
    foreignKeys = [
        ForeignKey(
            entity = SkillEntity::class,
            parentColumns = ["id"],
            childColumns = ["skillId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = SubskillEntity::class,
            parentColumns = ["id"],
            childColumns = ["subskillId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("skillId"), Index("subskillId"), Index("startedAtEpochMs")]
)
data class PracticeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val skillId: Long,
    val subskillId: Long?,
    val skillTitleSnapshot: String,
    val subskillTitleSnapshot: String?,
    val colorSnapshotArgb: Long,
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long,
    val durationSeconds: Long,
    val score: Double?,
    val notes: String?,
    val satisfaction: Int?
)

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = SubskillEntity::class,
            parentColumns = ["id"],
            childColumns = ["subskillId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subskillId"), Index("triggerAtEpochMs")]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subskillId: Long,
    val triggerAtEpochMs: Long,
    val label: String,
    val deliveredAtEpochMs: Long?
)
