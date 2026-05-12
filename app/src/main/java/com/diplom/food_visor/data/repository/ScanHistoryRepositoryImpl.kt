package com.diplom.food_visor.data.repository

import com.diplom.food_visor.data.db.dao.ScanHistoryDao
import com.diplom.food_visor.data.mapper.toHistoryEntity
import com.diplom.food_visor.data.mapper.toHistoryScanItem
import com.diplom.food_visor.domain.model.HistoryScanItem
import com.diplom.food_visor.domain.model.ScanResult
import com.diplom.food_visor.domain.repository.ScanHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ScanHistoryRepositoryImpl(
    private val dao: ScanHistoryDao
) : ScanHistoryRepository {

    override fun getHistory(): Flow<List<HistoryScanItem>> =
        dao.getAllFlow().map { entities -> entities.map { it.toHistoryScanItem() } }

    override suspend fun save(result: ScanResult) {
        dao.insert(result.toHistoryEntity())
    }
}
