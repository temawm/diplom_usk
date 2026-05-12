package com.diplom.food_visor.domain.model

data class HistoryScanItem(
    val id: Long,
    val timestamp: Long,
    val ingredientCount: Int,
    val highRiskCount: Int,
    val moderateRiskCount: Int,
    val allergenCount: Int,
    val ingredients: List<Ingredient>,
    val rawText: String
)
