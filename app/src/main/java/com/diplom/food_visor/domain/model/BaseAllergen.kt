package com.diplom.food_visor.domain.model

data class BaseAllergen(
    val name: String,
    val group: String,
    val stems: List<String>
)
