package com.diplom.food_visor.domain.repository

import com.diplom.food_visor.domain.model.Ingredient

interface IngredientRepository {
    suspend fun findByECode(eCode: String): Ingredient?
    suspend fun findByName(name: String): Ingredient?
    suspend fun findAll(): List<Ingredient>
}
