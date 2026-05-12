package com.diplom.food_visor.data

import com.diplom.food_visor.domain.model.ScanResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ScanStore {
    private val _result = MutableStateFlow<ScanResult?>(null)
    val result: StateFlow<ScanResult?> = _result.asStateFlow()

    fun set(result: ScanResult) { _result.value = result }
    fun clear() { _result.value = null }
}
