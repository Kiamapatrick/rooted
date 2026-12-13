package com.rooted.app.domain.model

import android.os.SystemClock
import java.time.DayOfWeek
import kotlin.math.abs
import kotlin.math.max

enum class SessionType(val title: String) {
    CHEST_TRICEPS("Chest & triceps"),
    ARMS_BACK("Arms & back"),
    SHOULDERS("Shoulders"),
    CHEST_SHOULDERS("Chest & shoulders"),
    REST("Rest")
}

enum class DayStatus { TRAINED, RESTED }

data class Exercise(
    val id: String,
    val name: String,
    val cue: String,
    val sets: Int,
    val minReps: Int,
    val maxReps: Int
)

data class WorkoutDay(
    val dateEpochDay: Long,
    val status: DayStatus,
    val session: SessionType,
    val sessionStartEpochMillis: Long = 0L,
    val sessionStartElapsedRealtime: Long = 0L,
    val sessionDurationMillis: Long = 0L,
    val sessionActive: Boolean = false
) {
    /** Calculate current elapsed time in milliseconds, accounting for potential device reboot.
     * Uses a dual-clock approach with fallback: prefers monotonic clock when valid,
     * falls back to epoch time when monotonic clock has reset (reboot) or drifted significantly. */
    fun elapsedMillis(
        nowEpoch: Long = System.currentTimeMillis(),
        nowElapsed: Long = try { SystemClock.elapsedRealtime() } catch (_: Throwable) { nowEpoch }
    ): Long {
        if (!sessionActive) return sessionDurationMillis
        val monotonicElapsed = nowElapsed - sessionStartElapsedRealtime + sessionDurationMillis
        val epochElapsed = nowEpoch - sessionStartEpochMillis + sessionDurationMillis
        
        // Detect reboot: if monotonic clock appears to have reset (negative or too large elapsed)
        // or if the two clocks disagree by more than a reasonable threshold (5 minutes),
        // fall back to epoch time which is more reliable across reboots.
        val monotonicValid = monotonicElapsed >= 0 && monotonicElapsed < 24 * 60 * 60 * 1000
        val clocksAgree = abs(monotonicElapsed - epochElapsed) < 5 * 60 * 1000
        
        // Prefer monotonic when valid and clocks agree; otherwise use epoch fallback
        val elapsed = if (monotonicValid && clocksAgree) monotonicElapsed else epochElapsed
        
        // Never return negative duration, even if clocks are messed up
        return max(elapsed, 0L)
    }
}

data class SetLog(
    val dateEpochDay: Long,
    val exerciseId: String,
    val setIndex: Int,
    val reps: Int,
    val durationSeconds: Int = 0
)

object WorkoutPlan {
    private val pushUp = Exercise("push_up", "Push-ups", "Body in one line, chest near the floor.", 3, 12, 15)
    private val widePushUp = Exercise("wide_push_up", "Wide push-ups", "Hands wider than shoulders, lower with control.", 3, 10, 15)
    private val diamondPushUp = Exercise("diamond_push_up", "Diamond push-ups", "Hands close under the chest, elbows in.", 3, 8, 12)
    private val declinePushUp = Exercise("decline_push_up", "Decline push-ups", "Feet on a sturdy chair, hips level.", 3, 8, 12)
    private val pikePushUp = Exercise("pike_push_up", "Pike push-ups", "Hips high, lower your head toward the floor.", 4, 6, 10)
    private val chairDip = Exercise("chair_dip", "Chair dips", "Chair against a wall, shoulders down, elbows back.", 3, 10, 15)
    private val shoulderTap = Exercise("shoulder_tap", "Plank shoulder taps", "Feet apart, keep hips still.", 3, 20, 30)
    private val ytRaise = Exercise("yt_raise", "Prone Y-T raises", "Lie face down, lift arms in a Y then a T.", 3, 10, 12)
    private val backpackCurl = Exercise("backpack_curl", "Backpack curls", "Elbows by your sides, no swinging.", 4, 10, 15)
    private val backpackRow = Exercise("backpack_row", "Backpack rows", "Hinge at the hips, pull to your stomach.", 4, 10, 15)

    fun sessionFor(day: DayOfWeek): SessionType = when (day) {
        DayOfWeek.MONDAY -> SessionType.CHEST_TRICEPS
        DayOfWeek.TUESDAY -> SessionType.ARMS_BACK
        DayOfWeek.THURSDAY -> SessionType.SHOULDERS
        DayOfWeek.SATURDAY -> SessionType.CHEST_SHOULDERS
        DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY -> SessionType.REST
    }

    fun exercisesFor(session: SessionType): List<Exercise> = when (session) {
        SessionType.CHEST_TRICEPS -> listOf(pushUp, widePushUp, diamondPushUp, chairDip)
        SessionType.ARMS_BACK -> listOf(backpackCurl, backpackRow, ytRaise)
        SessionType.SHOULDERS -> listOf(pikePushUp, shoulderTap, ytRaise, chairDip)
        SessionType.CHEST_SHOULDERS -> listOf(
            declinePushUp,
            pushUp,
            pikePushUp.copy(sets = 3),
            backpackCurl.copy(sets = 3)
        )
        SessionType.REST -> emptyList()
    }
}