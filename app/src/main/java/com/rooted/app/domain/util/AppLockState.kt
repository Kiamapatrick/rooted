package com.rooted.app.domain.util

import com.rooted.app.domain.model.LockTimeout
import java.time.Clock

class AppLockState(
    private val clock: Clock = Clock.systemUTC()
) {
    private var backgroundTimeMillis: Long? = null
    var isLocked: Boolean = false
        private set

    fun onEnterBackground(appLockEnabled: Boolean) {
        if (appLockEnabled) {
            backgroundTimeMillis = clock.millis()
        }
    }

    fun onEnterForeground(appLockEnabled: Boolean, timeout: LockTimeout, isColdStart: Boolean): Boolean {
        if (!appLockEnabled) {
            isLocked = false
            return false
        }

        if (isColdStart) {
            isLocked = true
            return true
        }

        val bgTime = backgroundTimeMillis
        if (bgTime == null) {
            return isLocked
        }

        val elapsedMillis = clock.millis() - bgTime
        val shouldLock = when (timeout) {
            LockTimeout.Immediate -> true
            LockTimeout.OneMinute -> elapsedMillis >= 60_000L
            LockTimeout.FiveMinutes -> elapsedMillis >= 300_000L
            LockTimeout.Never -> false
        }

        if (shouldLock) {
            isLocked = true
        }
        return isLocked
    }

    fun unlock() {
        isLocked = false
        backgroundTimeMillis = null
    }

    fun resetBackgroundTime() {
        backgroundTimeMillis = null
    }
}
