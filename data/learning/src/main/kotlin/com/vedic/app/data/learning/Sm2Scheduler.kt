package com.vedic.app.data.learning

import kotlin.math.max
import kotlin.math.roundToInt

enum class ReviewQuality(val grade: Int, val displayName: String, val hint: String) {
    AGAIN(grade = 1, displayName = "Again", hint = "Reset"),
    HARD(grade = 3, displayName = "Hard", hint = "Soon"),
    GOOD(grade = 4, displayName = "Good", hint = "Normal"),
    EASY(grade = 5, displayName = "Easy", hint = "Longer"),
}

data class Sm2State(
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val dueEpochMs: Long = 0L,
)

/**
 * Pure SuperMemo-2 spaced repetition scheduler for Vedic Sanskrit vocabulary flashcards.
 */
object Sm2Scheduler {

    private const val DAY_MS = 24L * 60L * 60L * 1000L
    private const val MIN_EASE = 1.3

    fun scheduleNext(
        current: Sm2State,
        quality: ReviewQuality,
        nowEpochMs: Long,
    ): Sm2State {
        val q = quality.grade
        val updatedEase = max(
            MIN_EASE,
            current.easeFactor + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)),
        )

        if (q < 3) {
            return Sm2State(
                easeFactor = updatedEase,
                intervalDays = 1,
                repetitions = 0,
                dueEpochMs = nowEpochMs + DAY_MS,
            )
        }

        val nextRepetitions = current.repetitions + 1
        val nextIntervalDays = when (nextRepetitions) {
            1 -> 1
            2 -> 6
            else -> {
                val scaled = (current.intervalDays * updatedEase).roundToInt()
                val bonus = if (quality == ReviewQuality.EASY) 1 else 0
                max(current.intervalDays + 1, scaled + bonus)
            }
        }

        val intervalMs = when (quality) {
            ReviewQuality.HARD -> max(12L * 60L * 60L * 1000L, (nextIntervalDays * DAY_MS * 0.8).toLong())
            else -> nextIntervalDays * DAY_MS
        }

        return Sm2State(
            easeFactor = updatedEase,
            intervalDays = nextIntervalDays,
            repetitions = nextRepetitions,
            dueEpochMs = nowEpochMs + intervalMs,
        )
    }
}
