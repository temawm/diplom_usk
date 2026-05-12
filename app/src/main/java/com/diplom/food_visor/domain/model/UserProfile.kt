package com.diplom.food_visor.domain.model

data class UserProfile(
    val allergens: List<String> = emptyList(),
    val sensitivities: List<String> = emptyList()
)
