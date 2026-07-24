package com.neverland.grindcore.data.local

import com.neverland.grindcore.domain.FocusSettings
import com.neverland.grindcore.domain.PracticeSession
import com.neverland.grindcore.domain.Reminder
import com.neverland.grindcore.domain.Skill
import com.neverland.grindcore.domain.Subskill
import java.time.Instant

private const val Separator = "\u001F"

fun SkillWithSubskills.toDomain(
    volume: SkillVolume?,
    subskillVolumes: Map<Long, SubskillVolume> = emptyMap()
): Skill {
    val focus = FocusSettings(
        askOpinion = skill.askOpinion,
        opinionQuestion = skill.opinionQuestion,
        opinionAnswers = skill.opinionAnswers.decodeList(),
        allowNotes = skill.allowNotes,
        allowScore = skill.allowScore,
        scoreMin = skill.scoreMin,
        scoreMax = skill.scoreMax,
        scorePrecision = skill.scorePrecision,
        blockingLevel = skill.blockingLevel,
        selectedPackages = skill.selectedPackages.decodeList().toSet()
    )
    return Skill(
        id = skill.id,
        title = skill.title,
        color = skill.colorArgb,
        manualOrder = skill.manualOrder,
        pulseMode = skill.pulseMode,
        focusSettings = focus,
        createdAt = Instant.ofEpochMilli(skill.createdAtEpochMs),
        lastUsedAt = skill.lastUsedAtEpochMs?.let(Instant::ofEpochMilli),
        subskills = subskills.sortedBy { it.manualOrder }.map { it.toDomain(subskillVolumes[it.id]) },
        totalDurationSeconds = volume?.totalDurationSeconds ?: 0L,
        totalScore = volume?.totalScore ?: 0.0
    )
}

fun Skill.toEntity(): SkillEntity = SkillEntity(
    id = id,
    title = title,
    colorArgb = color,
    manualOrder = manualOrder,
    pulseMode = pulseMode,
    askOpinion = focusSettings.askOpinion,
    opinionQuestion = focusSettings.opinionQuestion,
    opinionAnswers = focusSettings.opinionAnswers.encodeList(),
    allowNotes = focusSettings.allowNotes,
    allowScore = focusSettings.allowScore,
    scoreMin = focusSettings.scoreMin,
    scoreMax = focusSettings.scoreMax,
    scorePrecision = focusSettings.scorePrecision,
    blockingLevel = focusSettings.blockingLevel,
    selectedPackages = focusSettings.selectedPackages.toList().encodeList(),
    createdAtEpochMs = createdAt.toEpochMilli(),
    lastUsedAtEpochMs = lastUsedAt?.toEpochMilli(),
    deletedAtEpochMs = null
)

fun SubskillEntity.toDomain(volume: SubskillVolume? = null): Subskill = Subskill(
    id = id,
    skillId = skillId,
    title = title,
    manualOrder = manualOrder,
    deadlineAt = deadlineAtEpochMs?.let(Instant::ofEpochMilli),
    expiredAcknowledged = expiredAcknowledged,
    totalDurationSeconds = volume?.totalDurationSeconds ?: 0L,
    totalScore = volume?.totalScore ?: 0.0
)

fun Subskill.toEntity(): SubskillEntity = SubskillEntity(
    id = id,
    skillId = skillId,
    title = title,
    manualOrder = manualOrder,
    deadlineAtEpochMs = deadlineAt?.toEpochMilli(),
    expiredAcknowledged = expiredAcknowledged
)

fun PracticeSessionEntity.toDomain(): PracticeSession = PracticeSession(
    id = id,
    skillId = skillId,
    subskillId = subskillId,
    skillTitleSnapshot = skillTitleSnapshot,
    subskillTitleSnapshot = subskillTitleSnapshot,
    colorSnapshot = colorSnapshotArgb,
    startedAt = Instant.ofEpochMilli(startedAtEpochMs),
    endedAt = Instant.ofEpochMilli(endedAtEpochMs),
    durationSeconds = durationSeconds,
    score = score,
    notes = notes,
    satisfaction = satisfaction
)

fun PracticeSession.toEntity(): PracticeSessionEntity = PracticeSessionEntity(
    id = id,
    skillId = skillId,
    subskillId = subskillId,
    skillTitleSnapshot = skillTitleSnapshot,
    subskillTitleSnapshot = subskillTitleSnapshot,
    colorSnapshotArgb = colorSnapshot,
    startedAtEpochMs = startedAt.toEpochMilli(),
    endedAtEpochMs = endedAt.toEpochMilli(),
    durationSeconds = durationSeconds,
    score = score,
    notes = notes,
    satisfaction = satisfaction
)

fun Reminder.toEntity(): ReminderEntity = ReminderEntity(
    id = id,
    subskillId = subskillId,
    triggerAtEpochMs = triggerAt.toEpochMilli(),
    label = label,
    deliveredAtEpochMs = deliveredAt?.toEpochMilli()
)

fun ReminderEntity.toDomain(): Reminder = Reminder(
    id = id,
    subskillId = subskillId,
    triggerAt = Instant.ofEpochMilli(triggerAtEpochMs),
    label = label,
    deliveredAt = deliveredAtEpochMs?.let(Instant::ofEpochMilli)
)

private fun List<String>.encodeList(): String = joinToString(Separator)
private fun String.decodeList(): List<String> = if (isBlank()) emptyList() else split(Separator)
