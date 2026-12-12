package com.rooted.app.domain.util

import com.rooted.app.domain.model.LockTimeout
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Clock

sealed interface LockState {
    object Loading : LockState
    object Locked : LockState
    object Unlocked : LockState
}

class AppLockState(
    private val clock: Clock = Clock.systemUTC()
) {
    private val _lockState = MutableStateFlow<LockState>(LockState.Loading)
    val lockState: StateFlow<LockState> = _lockState.asStateFlow()

    private var backgroundTimeMillis: Long? = null
    var authInProgress: Boolean = false
        set(value) {
            field = value
            if (value) {
                backgroundTimeMillis = null
            }
        }

    fun initSettings(appLockEnabled: Boolean) {
        if (_lockState.value is LockState.Loading) {
            if (appLockEnabled) {
                _lockState.value = LockState.Locked
            } else {
                _lockState.value = LockState.Unlocked
            }
        }
    }

    fun onSettingsChanged(appLockEnabled: Boolean) {
        if (!appLockEnabled) {
            _lockState.value = LockState.Unlocked
            backgroundTimeMillis = null
            authInProgress = false
        }
    }

    fun onEnterBackground(appLockEnabled: Boolean) {
        if (authInProgress) return
        if (appLockEnabled) {
            backgroundTimeMillis = clock.millis()
        }
    }

    fun onEnterForeground(appLockEnabled: Boolean, timeout: LockTimeout) {
        if (authInProgress) return
        if (!appLockEnabled) {
            _lockState.value = LockState.Unlocked
            return
        }

        if (_lockState.value is LockState.Loading) {
            _lockState.value = LockState.Locked
            return
        }

        if (_lockState.value is LockState.Locked) {
            return
        }

        val bgTime = backgroundTimeMillis
        if (bgTime == null) {
            _lockState.value = LockState.Locked
            return
        }

        val elapsedMillis = clock.millis() - bgTime
        val shouldLock = when (timeout) {
            LockTimeout.Immediate -> true
            LockTimeout.OneMinute -> elapsedMillis >= 60_000L
            LockTimeout.FiveMinutes -> elapsedMillis >= 300_000L
            LockTimeout.Never -> false
        }

        if (shouldLock) {
            _lockState.value = LockState.Locked
        }
        backgroundTimeMillis = null
    }

    fun unlock() {
        _lockState.value = LockState.Unlocked
        backgroundTimeMillis = null
        authInProgress = false
    }

    fun lock() {
        _lockState.value = LockState.Locked
    }
}
