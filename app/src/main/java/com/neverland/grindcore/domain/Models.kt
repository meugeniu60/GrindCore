package com.neverland.grindcore.domain

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import java.time.Instant

enum class SortMode { LastUsed, Alphabetical, Manual }
enum class SortDirection { Ascending, Descending }
enum class PulseMode { Off, Breathe, Slow }
enum class BlockingLevel {
    Off,
    AppOnly,
    IgnoreList,
    BlockList;

    companion object {
        fun fromStored(value: String): BlockingLevel = when (value) {
            "AllowList" -> IgnoreList
            else -> valueOf(value)
        }
    }
}
enum class StoryMetric { Duration, Score, Satisfaction, SatisfactionDuration, RecoveryTime }

data class Skill(
    val id: Long = 0,
    val title: String,
    val color: Long,
    val manualOrder: Int = 0,
    val pulseMode: PulseMode = PulseMode.Breathe,
    val focusSettings: FocusSettings = FocusSettings(),
    val createdAt: Instant = Instant.now(),
    val lastUsedAt: Instant? = null,
    val subskills: List<Subskill> = emptyList(),
    val totalDurationSeconds: Long = 0,
    val totalScore: Double = 0.0
)

data class Subskill(
    val id: Long = 0,
    val skillId: Long,
    val title: String,
    val manualOrder: Int = 0,
    val deadlineAt: Instant? = null,
    val expiredAcknowledged: Boolean = false,
    val totalDurationSeconds: Long = 0,
    val totalScore: Double = 0.0
)

data class FocusSettings(
    val askOpinion: Boolean = true,
    val opinionQuestion: String = "How do you feel about what you achieved in this session?",
    val opinionAnswers: List<String> = listOf("Good", "Pretty good, I think", "I don't know", "Pretty bad"),
    val allowNotes: Boolean = false,
    val allowScore: Boolean = false,
    val scoreMin: Double = 0.0,
    val scoreMax: Double = 1000.0,
    val scorePrecision: Int = 0,
    val blockingLevel: BlockingLevel = BlockingLevel.Off,
    val selectedPackages: Set<String> = emptySet()
)

data class PracticeSession(
    val id: Long = 0,
    val skillId: Long,
    val subskillId: Long?,
    val skillTitleSnapshot: String,
    val subskillTitleSnapshot: String?,
    val colorSnapshot: Long,
    val startedAt: Instant,
    val endedAt: Instant,
    val durationSeconds: Long,
    val score: Double?,
    val notes: String?,
    val satisfaction: Int?
)

data class Reminder(
    val id: Long = 0,
    val subskillId: Long,
    val triggerAt: Instant,
    val label: String,
    val deliveredAt: Instant? = null
)

data class GlobalSettings(
    val sortMode: SortMode = SortMode.LastUsed,
    val sortDirection: SortDirection = SortDirection.Descending,
    val cloudBackupEnabled: Boolean = false,
    val encryptedLocalExportEnabled: Boolean = true
)

data class InstalledApp(
    val packageName: String,
    val label: String
)

fun Long.toComposeColor(): Color = Color(toInt())
fun Color.toPersistedArgb(): Long = toArgb().toLong()
