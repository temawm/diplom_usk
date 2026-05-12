package com.diplom.food_visor.domain.repository

import com.diplom.food_visor.domain.model.HistoryScanItem
import com.diplom.food_visor.domain.model.ScanResult
import kotlinx.coroutines.flow.Flow

interface ScanHistoryRepository {
    fun getHistory(): Flow<List<HistoryScanItem>>
    suspend fun save(result: ScanResult)
}
