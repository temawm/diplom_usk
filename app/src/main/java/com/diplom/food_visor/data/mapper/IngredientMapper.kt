package com.diplom.food_visor.data.mapper

import com.diplom.food_visor.data.db.entity.IngredientEntity
import com.diplom.food_visor.domain.model.Ingredient
import com.diplom.food_visor.domain.model.RiskLevel

fun IngredientEntity.toDomain(): Ingredient = Ingredient(
    id = id,
    nameRu = nameRu,
    nameLat = nameLat,
    eCode = eCode,
    category = category,
    description = description,
    baseRisk = baseRisk,
    riskLevel = when {
        baseRisk < 0.35f -> RiskLevel.LOW
        baseRisk < 0.65f -> RiskLevel.MODERATE
        else -> RiskLevel.HIGH
    }
)
