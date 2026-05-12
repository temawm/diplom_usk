package com.diplom.food_visor.domain.repository

import com.diplom.food_visor.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    fun getProfile(): Flow<UserProfile>
    suspend fun addAllergen(name: String)
    suspend fun removeAllergen(name: String)
    suspend fun addSensitivity(name: String)
    suspend fun removeSensitivity(name: String)
}
