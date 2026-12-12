package com.rooted.app.domain.model

data class NutritionDay(
    val dateEpochDay: Long,
    val breakfast: Int = 0,
    val lunch: Int = 0,
    val dinner: Int = 0,
    val snacks: Int = 0,
    val proteinGrams: Int = 0,
    val waterGlasses: Int = 0
) {
    val totalMeals: Int get() = breakfast + lunch + dinner + snacks
}
