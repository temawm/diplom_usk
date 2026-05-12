package com.diplom.food_visor.domain.usecase

import com.diplom.food_visor.domain.model.ScanResult
import com.diplom.food_visor.domain.repository.ScanHistoryRepository

class SaveScanHistoryUseCase(
    private val repository: ScanHistoryRepository
) {
    suspend operator fun invoke(result: ScanResult) = repository.save(result)
}
