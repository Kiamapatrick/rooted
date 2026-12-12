package com.rooted.app.domain.util

import java.time.LocalDate

interface ClockProvider {
    fun today(): LocalDate
    fun todayEpochDay(): Long = today().toEpochDay()
}

class SystemClockProvider : ClockProvider {
    override fun today(): LocalDate = LocalDate.now()
}