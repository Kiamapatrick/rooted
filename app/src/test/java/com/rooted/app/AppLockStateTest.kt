package com.rooted.app

import com.rooted.app.domain.model.LockTimeout
import com.rooted.app.domain.util.AppLockState
import com.rooted.app.domain.util.LockState
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class FakeClock(private var instant: Instant) : Clock() {
    override fun getZone(): ZoneId = ZoneId.of("UTC")
    override fun withZone(zone: ZoneId?): Clock = this
    override fun instant(): Instant = instant
    fun advance(millis: Long) {
        instant = instant.plusMillis(millis)
    }
}

class AppLockStateTest {

    @Test
    fun coldStart_withLockOn_isLocked() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val state = AppLockState(clock)
        state.initSettings(appLockEnabled = true)
        assertEquals(LockState.Locked, state.lockState.value)
    }

    @Test
    fun coldStart_withLockOff_isUnlocked() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val state = AppLockState(clock)
        state.initSettings(appLockEnabled = false)
        assertEquals(LockState.Unlocked, state.lockState.value)
    }

    @Test
    fun foregroundEvent_whileLoading_doesNotChangeState() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val state = AppLockState(clock)
        assertEquals(LockState.Loading, state.lockState.value)

        state.onEnterForeground(true, LockTimeout.Immediate)
        assertEquals(LockState.Loading, state.lockState.value)
    }

    @Test
    fun foregroundEvent_beforeSettingsLoad_thenInitTrue_isLocked() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val state = AppLockState(clock)
        assertEquals(LockState.Loading, state.lockState.value)

        state.onEnterForeground(true, LockTimeout.Immediate)
        assertEquals(LockState.Loading, state.lockState.value)

        state.initSettings(true)
        assertEquals(LockState.Locked, state.lockState.value)
    }

    @Test
    fun foregroundEvent_beforeSettingsLoad_thenInitFalse_isUnlocked() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val state = AppLockState(clock)
        assertEquals(LockState.Loading, state.lockState.value)

        state.onEnterForeground(true, LockTimeout.Immediate)
        assertEquals(LockState.Loading, state.lockState.value)

        state.initSettings(false)
        assertEquals(LockState.Unlocked, state.lockState.value)
    }

    @Test
    fun timeouts_behavior() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val state = AppLockState(clock)
        state.initSettings(appLockEnabled = true)
        state.unlock()
        assertEquals(LockState.Unlocked, state.lockState.value)

        // Immediate: background then foreground -> Locked
        state.onEnterBackground(true)
        clock.advance(10L)
        state.onEnterForeground(true, LockTimeout.Immediate)
        assertEquals(LockState.Locked, state.lockState.value)

        state.unlock()

        // OneMinute: background then foreground after 30s -> Unlocked, after 65s -> Locked
        state.onEnterBackground(true)
        clock.advance(30_000L)
        state.onEnterForeground(true, LockTimeout.OneMinute)
        assertEquals(LockState.Unlocked, state.lockState.value)

        state.onEnterBackground(true)
        clock.advance(65_000L)
        state.onEnterForeground(true, LockTimeout.OneMinute)
        assertEquals(LockState.Locked, state.lockState.value)

        state.unlock()

        // FiveMinutes: background then foreground after 4 mins -> Unlocked, after 6 mins -> Locked
        state.onEnterBackground(true)
        clock.advance(240_000L)
        state.onEnterForeground(true, LockTimeout.FiveMinutes)
        assertEquals(LockState.Unlocked, state.lockState.value)

        state.onEnterBackground(true)
        clock.advance(360_000L)
        state.onEnterForeground(true, LockTimeout.FiveMinutes)
        assertEquals(LockState.Locked, state.lockState.value)

        state.unlock()

        // Never: never locks
        state.onEnterBackground(true)
        clock.advance(999_000L)
        state.onEnterForeground(true, LockTimeout.Never)
        assertEquals(LockState.Unlocked, state.lockState.value)
    }

    @Test
    fun stateSurvivesActivityRecreation() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val state = AppLockState(clock)
        state.initSettings(appLockEnabled = true)
        state.unlock()

        state.onEnterBackground(true)
        clock.advance(100L)
        state.onEnterForeground(true, LockTimeout.Immediate)
        assertEquals(LockState.Locked, state.lockState.value)
    }

    @Test
    fun authInProgress_suppressesLocking() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val state = AppLockState(clock)
        state.initSettings(appLockEnabled = true)
        state.unlock()

        state.authInProgress = true
        state.onEnterBackground(true)
        clock.advance(1000L)
        state.onEnterForeground(true, LockTimeout.Immediate)
        assertEquals(LockState.Unlocked, state.lockState.value)
    }

    @Test
    fun settingsChangeFromOnToOff_unlocksImmediately() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val state = AppLockState(clock)
        state.initSettings(appLockEnabled = true)
        assertEquals(LockState.Locked, state.lockState.value)

        state.onSettingsChanged(false)
        assertEquals(LockState.Unlocked, state.lockState.value)
    }
}
