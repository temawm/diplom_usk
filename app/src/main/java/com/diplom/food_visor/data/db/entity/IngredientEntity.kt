package com.diplom.food_visor.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ingredient")
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameRu: String,
    val nameLat: String,
    val eCode: String?,
    val category: String,
    val description: String,
    val baseRisk: Float
)
