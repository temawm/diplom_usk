package com.diplom.food_visor.data.repository

import com.diplom.food_visor.data.db.dao.UserAllergenDao
import com.diplom.food_visor.data.db.dao.UserSensitivityDao
import com.diplom.food_visor.data.db.entity.UserAllergenEntity
import com.diplom.food_visor.data.db.entity.UserSensitivityEntity
import com.diplom.food_visor.domain.model.UserProfile
import com.diplom.food_visor.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class UserProfileRepositoryImpl(
    private val allergenDao: UserAllergenDao,
    private val sensitivityDao: UserSensitivityDao
) : UserProfileRepository {

    override fun getProfile(): Flow<UserProfile> =
        allergenDao.getAllFlow().combine(sensitivityDao.getAllFlow()) { allergens, sensitivities ->
            UserProfile(
                allergens = allergens.map { it.name },
                sensitivities = sensitivities.map { it.name }
            )
        }

    override suspend fun addAllergen(name: String) =
        allergenDao.insert(UserAllergenEntity(name = name))

    override suspend fun removeAllergen(name: String) =
        allergenDao.deleteByName(name)

    override suspend fun addSensitivity(name: String) =
        sensitivityDao.insert(UserSensitivityEntity(name = name))

    override suspend fun removeSensitivity(name: String) =
        sensitivityDao.deleteByName(name)
}
