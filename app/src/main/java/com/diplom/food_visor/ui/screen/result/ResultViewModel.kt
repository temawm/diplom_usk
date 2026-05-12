package com.diplom.food_visor.ui.screen.result

import androidx.lifecycle.ViewModel
import com.diplom.food_visor.data.ScanStore
import com.diplom.food_visor.domain.model.ScanResult
import kotlinx.coroutines.flow.StateFlow

class ResultViewModel(
    private val scanStore: ScanStore
) : ViewModel() {
    val result: StateFlow<ScanResult?> = scanStore.result
}
