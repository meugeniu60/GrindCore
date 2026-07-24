package com.neverland.grindcore.domain

import kotlin.math.floor
import kotlin.math.max

/**
 * Converts cumulative deliberate-practice volume into the visible GrindCore level.
 *
 * Duration is measured in minutes. Score milestones are scaled when the user's
 * maximum score differs from the default 1000-point scale.
 */
object LevelCalculator {
    data class Progress(
        val level: Int,
        val fractionToNext: Float
    )

    fun levelFor(
        durationSeconds: Long,
        scoreVolume: Double,
        scoreEnabled: Boolean,
        scoreMax: Double
    ): Int = progressFor(durationSeconds, scoreVolume, scoreEnabled, scoreMax).level

    fun progressFor(
        durationSeconds: Long,
        scoreVolume: Double,
        scoreEnabled: Boolean,
        scoreMax: Double
    ): Progress {
        val durationMinutes = durationSeconds / 60.0
        val scoreScale = if (scoreMax <= 0.0) 1.0 else scoreMax / 1000.0
        val scaledScore = scoreVolume / scoreScale
        val value = if (scoreEnabled) scaledScore else durationMinutes

        val level = when {
            value < 10.0 -> 1
            value < 30.0 -> 2
            value < 120.0 -> 3
            value < 480.0 -> 4
            value < 1440.0 -> 5
            value < 2880.0 -> 6
            value < 11520.0 -> 7 + floor((value - 1440.0) / 1440.0).toInt()
            value < 43200.0 -> 15 + floor((value - 11520.0) / 10080.0).toInt()
            value < 525600.0 -> 25 + floor((value - 43200.0) / 43200.0).toInt()
            else -> 50 + floor((value - 525600.0) / 525600.0).toInt()
        }.coerceAtLeast(1)
        val previous = milestoneForLevel(level)
        val next = milestoneForLevel(level + 1)
        val fraction = if (next <= previous) 0f else ((value - previous) / (next - previous)).coerceIn(0.0, 1.0).toFloat()
        return Progress(level, fraction)
    }

    fun consistentPractice(sessionsInLastSevenDays: Int): Boolean = sessionsInLastSevenDays >= 4

    private fun milestoneForLevel(level: Int): Double = when {
        level <= 1 -> 0.0
        level == 2 -> 10.0
        level == 3 -> 30.0
        level == 4 -> 120.0
        level == 5 -> 480.0
        level == 6 -> 1440.0
        level in 7..8 -> 2880.0
        level in 9..13 -> 1440.0 + (level - 7) * 1440.0
        level in 14..15 -> 11520.0
        level in 16..18 -> 11520.0 + (level - 15) * 10080.0
        level in 19..25 -> 43200.0
        level in 26..36 -> 43200.0 + (level - 25) * 43200.0
        level in 37..50 -> 525600.0
        else -> 525600.0 + (level - 50) * 525600.0
    }
}
