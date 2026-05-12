package com.diplom.food_visor.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.diplom.food_visor.data.db.entity.UserSensitivityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserSensitivityDao {
    @Query("SELECT * FROM user_sensitivity")
    fun getAllFlow(): Flow<List<UserSensitivityEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(sensitivity: UserSensitivityEntity)

    @Query("DELETE FROM user_sensitivity WHERE name = :name")
    suspend fun deleteByName(name: String)
}
