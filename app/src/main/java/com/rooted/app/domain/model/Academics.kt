package com.rooted.app.domain.model

import java.time.LocalDate
import java.time.LocalTime

data class AcademicPlan(
    val version: Int,
    val examsBegin: LocalDate,
    val units: List<AcademicUnit>,
    val days: List<PlanDay>,
    val topics: List<Topic>,
    val labs: List<Lab>,
    val openItems: List<OpenItem>
)

data class AcademicUnit(
    val key: String,
    val name: String
)

data class PlanDay(
    val date: LocalDate,
    val phase: String,
    val note: String,
    val items: List<PlanItem>
)

data class PlanItem(
    val id: String,
    val kind: String,
    val start: LocalTime,
    val end: LocalTime,
    val title: String,
    val alarm: String,
    val required: Boolean,
    val initialDone: Boolean
)

data class Topic(
    val id: String,
    val unit: String,
    val section: String,
    val topic: String,
    val firstPass: LocalDate?
)

data class Lab(
    val id: String,
    val title: String,
    val planned: LocalDate?,
    val explain: String,
    val code: String
)

data class OpenItem(
    val id: String,
    val item: String,
    val why: String
)
