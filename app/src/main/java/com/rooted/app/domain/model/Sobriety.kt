package com.rooted.app.domain.model

data class Sobriety(
    val id: Long = 1L,
    val startDateEpochDays: Long,
    val startedAtMillis: Long = 0L
)