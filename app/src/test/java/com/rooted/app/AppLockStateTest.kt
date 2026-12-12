package com.rooted.app

import com.rooted.app.domain.model.LockTimeout
import com.rooted.app.domain.util.AppLockState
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
    fun coldStart_locksWhenAppLockEnabled() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val lockState = AppLockState(clock)

        val locked = lockState.onEnterForeground(appLockEnabled = true, timeout = LockTimeout.Immediate, isColdStart = true)
        assertEquals(true, locked)
        assertEquals(true, lockState.isLocked)
    }

    @Test
    fun immediateTimeout_locksAlways() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val lockState = AppLockState(clock)

        lockState.onEnterBackground(appLockEnabled = true)
        clock.advance(100L)
        val locked = lockState.onEnterForeground(appLockEnabled = true, timeout = LockTimeout.Immediate, isColdStart = false)
        assertEquals(true, locked)
    }

    @Test
    fun oneMinuteTimeout_respectsElapsedTime() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val lockState = AppLockState(clock)

        lockState.onEnterBackground(appLockEnabled = true)
        clock.advance(30_000L)
        var locked = lockState.onEnterForeground(appLockEnabled = true, timeout = LockTimeout.OneMinute, isColdStart = false)
        assertEquals(false, locked)

        lockState.resetBackgroundTime()
        lockState.onEnterBackground(appLockEnabled = true)
        clock.advance(65_000L)
        locked = lockState.onEnterForeground(appLockEnabled = true, timeout = LockTimeout.OneMinute, isColdStart = false)
        assertEquals(true, locked)
    }

    @Test
    fun neverTimeout_neverLocks() {
        val clock = FakeClock(Instant.ofEpochMilli(1000L))
        val lockState = AppLockState(clock)

        lockState.onEnterBackground(appLockEnabled = true)
        clock.advance(10_000_000L)
        val locked = lockState.onEnterForeground(appLockEnabled = true, timeout = LockTimeout.Never, isColdStart = false)
        assertEquals(false, locked)
    }
}
