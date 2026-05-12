package com.diplom.food_visor.domain.usecase

import com.diplom.food_visor.domain.repository.UserProfileRepository

class UpdateUserProfileUseCase(
    private val userProfileRepository: UserProfileRepository
) {
    suspend fun addAllergen(name: String) = userProfileRepository.addAllergen(name)
    suspend fun removeAllergen(name: String) = userProfileRepository.removeAllergen(name)
    suspend fun addSensitivity(name: String) = userProfileRepository.addSensitivity(name)
    suspend fun removeSensitivity(name: String) = userProfileRepository.removeSensitivity(name)
}
