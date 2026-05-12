package com.diplom.food_visor.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_allergen")
data class UserAllergenEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)
