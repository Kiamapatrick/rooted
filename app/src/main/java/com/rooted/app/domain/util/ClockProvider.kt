package com.rooted.app.domain.util

import android.os.SystemClock
import java.time.LocalDate

interface ClockProvider {
    fun today(): LocalDate
    fun todayEpochDay(): Long = today().toEpochDay()
    fun nowMillis(): Long = System.currentTimeMillis()
    fun elapsedRealtime(): Long = SystemClock.elapsedRealtime()
}

class SystemClockProvider : ClockProvider {
    override fun today(): LocalDate = LocalDate.now()
    override fun nowMillis(): Long = System.currentTimeMillis()
    override fun elapsedRealtime(): Long = SystemClock.elapsedRealtime()
}