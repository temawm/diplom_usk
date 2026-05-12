package com.diplom.food_visor.domain.usecase

import com.diplom.food_visor.domain.repository.ScanHistoryRepository

class GetScanHistoryUseCase(
    private val repository: ScanHistoryRepository
) {
    operator fun invoke() = repository.getHistory()
}
