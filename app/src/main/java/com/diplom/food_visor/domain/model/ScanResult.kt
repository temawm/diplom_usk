package com.diplom.food_visor.domain.model

data class ScanResult(
    val rawText: String,
    val compositionSection: String,
    val ingredients: List<Ingredient>,
    val ocrConfidence: Int = 0,
    val scanDurationMs: Long = 0
)
