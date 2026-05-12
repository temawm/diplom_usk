package com.diplom.food_visor.domain.model

data class Ingredient(
    val id: Long = 0,
    val nameRu: String,
    val nameLat: String = "",
    val eCode: String? = null,
    val category: String = "",
    val description: String = "",
    val baseRisk: Float = 0f,
    val isAllergen: Boolean = false,
    val isBaseAllergen: Boolean = false,
    val isUnknownECode: Boolean = false,
    val subSection: String = "",
    val riskLevel: RiskLevel = RiskLevel.LOW
)
