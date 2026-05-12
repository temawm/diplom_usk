package com.diplom.food_visor.di

import com.diplom.food_visor.data.repository.IngredientRepositoryImpl
import com.diplom.food_visor.data.repository.ScanHistoryRepositoryImpl
import com.diplom.food_visor.data.repository.UserProfileRepositoryImpl
import com.diplom.food_visor.domain.repository.IngredientRepository
import com.diplom.food_visor.domain.repository.ScanHistoryRepository
import com.diplom.food_visor.domain.repository.UserProfileRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<IngredientRepository> { IngredientRepositoryImpl(get()) }
    single<UserProfileRepository> { UserProfileRepositoryImpl(get(), get()) }
    single<ScanHistoryRepository> { ScanHistoryRepositoryImpl(get()) }
}
