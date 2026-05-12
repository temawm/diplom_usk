package com.diplom.food_visor.data.repository

import com.diplom.food_visor.data.db.dao.IngredientDao
import com.diplom.food_visor.data.mapper.toDomain
import com.diplom.food_visor.domain.model.Ingredient
import com.diplom.food_visor.domain.repository.IngredientRepository

class IngredientRepositoryImpl(
    private val dao: IngredientDao
) : IngredientRepository {

    override suspend fun findByECode(eCode: String): Ingredient? =
        dao.findByECode(eCode)?.toDomain()

    override suspend fun findByName(name: String): Ingredient? =
        dao.findByName(name)?.toDomain()

    override suspend fun findAll(): List<Ingredient> =
        dao.findAll().map { it.toDomain() }
}
