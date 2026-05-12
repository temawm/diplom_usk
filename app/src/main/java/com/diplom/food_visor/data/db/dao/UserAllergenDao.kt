package com.diplom.food_visor.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.diplom.food_visor.data.db.entity.UserAllergenEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAllergenDao {
    @Query("SELECT * FROM user_allergen")
    fun getAllFlow(): Flow<List<UserAllergenEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(allergen: UserAllergenEntity)

    @Query("DELETE FROM user_allergen WHERE name = :name")
    suspend fun deleteByName(name: String)
}
