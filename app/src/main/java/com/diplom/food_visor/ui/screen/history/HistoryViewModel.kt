package com.diplom.food_visor.ui.screen.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diplom.food_visor.data.ScanStore
import com.diplom.food_visor.domain.model.HistoryScanItem
import com.diplom.food_visor.domain.model.ScanResult
import com.diplom.food_visor.domain.usecase.GetScanHistoryUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HistoryViewModel(
    getHistoryUseCase: GetScanHistoryUseCase,
    private val scanStore: ScanStore
) : ViewModel() {

    val history: StateFlow<List<HistoryScanItem>> = getHistoryUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun loadScan(item: HistoryScanItem) {
        scanStore.set(
            ScanResult(
                rawText = item.rawText,
                compositionSection = "",
                ingredients = item.ingredients
            )
        )
    }
}
