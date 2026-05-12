package com.diplom.food_visor.domain.usecase

import com.diplom.food_visor.domain.model.UserProfile
import com.diplom.food_visor.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow

class GetUserProfileUseCase(
    private val userProfileRepository: UserProfileRepository
) {
    operator fun invoke(): Flow<UserProfile> = userProfileRepository.getProfile()
}
