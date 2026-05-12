package com.diplom.food_visor.ui.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diplom.food_visor.domain.model.UserProfile
import com.diplom.food_visor.domain.usecase.GetUserProfileUseCase
import com.diplom.food_visor.domain.usecase.UpdateUserProfileUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    getUserProfileUseCase: GetUserProfileUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase
) : ViewModel() {

    val profile: StateFlow<UserProfile> = getUserProfileUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserProfile())

    fun addAllergen(name: String) {
        viewModelScope.launch { updateUserProfileUseCase.addAllergen(name) }
    }

    fun removeAllergen(name: String) {
        viewModelScope.launch { updateUserProfileUseCase.removeAllergen(name) }
    }

    fun addSensitivity(name: String) {
        viewModelScope.launch { updateUserProfileUseCase.addSensitivity(name) }
    }

    fun removeSensitivity(name: String) {
        viewModelScope.launch { updateUserProfileUseCase.removeSensitivity(name) }
    }
}
