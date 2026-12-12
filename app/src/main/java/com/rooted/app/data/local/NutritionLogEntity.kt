package com.rooted.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rooted.app.domain.model.NutritionDay

@Entity(tableName = "nutrition_logs")
data class NutritionLogEntity(
    @PrimaryKey
    val dateEpochDay: Long,
    val breakfast: Int = 0,
    val lunch: Int = 0,
    val dinner: Int = 0,
    val snacks: Int = 0,
    val proteinGrams: Int = 0,
    val waterGlasses: Int = 0
)

fun NutritionLogEntity.toDomain() = NutritionDay(
    dateEpochDay = dateEpochDay,
    breakfast = breakfast,
    lunch = lunch,
    dinner = dinner,
    snacks = snacks,
    proteinGrams = proteinGrams,
    waterGlasses = waterGlasses
)

fun NutritionDay.toEntity() = NutritionLogEntity(
    dateEpochDay = dateEpochDay,
    breakfast = breakfast,
    lunch = lunch,
    dinner = dinner,
    snacks = snacks,
    proteinGrams = proteinGrams,
    waterGlasses = waterGlasses
)
