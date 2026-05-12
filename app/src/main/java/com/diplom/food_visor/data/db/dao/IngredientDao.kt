package com.diplom.food_visor.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.diplom.food_visor.data.db.entity.IngredientEntity

@Dao
interface IngredientDao {
    @Query("SELECT COUNT(*) FROM ingredient")
    suspend fun count(): Int

    @Query("SELECT * FROM ingredient WHERE LOWER(eCode) = LOWER(:eCode) LIMIT 1")
    suspend fun findByECode(eCode: String): IngredientEntity?

    @Query("SELECT * FROM ingredient WHERE LOWER(nameRu) = LOWER(:name) OR LOWER(nameLat) = LOWER(:name) LIMIT 1")
    suspend fun findByName(name: String): IngredientEntity?

    @Query("SELECT * FROM ingredient")
    suspend fun findAll(): List<IngredientEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ingredients: List<IngredientEntity>)

    @Query("DELETE FROM ingredient")
    suspend fun deleteAll()
}
