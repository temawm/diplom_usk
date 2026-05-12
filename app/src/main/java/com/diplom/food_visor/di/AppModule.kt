package com.diplom.food_visor.di

import com.diplom.food_visor.data.AllergenDetector
import com.diplom.food_visor.data.ScanStore
import com.diplom.food_visor.util.MetricsLogger
import com.diplom.food_visor.domain.usecase.AssessRiskUseCase
import com.diplom.food_visor.domain.usecase.GetScanHistoryUseCase
import com.diplom.food_visor.domain.usecase.GetUserProfileUseCase
import com.diplom.food_visor.domain.usecase.ParseCompositionUseCase
import com.diplom.food_visor.domain.usecase.SaveScanHistoryUseCase
import com.diplom.food_visor.domain.usecase.UpdateUserProfileUseCase
import com.diplom.food_visor.fuzzy.FuzzyRiskEngine
import com.diplom.food_visor.ocr.TesseractHelper
import com.diplom.food_visor.parser.CompositionParser
import com.diplom.food_visor.ui.screen.camera.CameraViewModel
import com.diplom.food_visor.ui.screen.history.HistoryViewModel
import com.diplom.food_visor.ui.screen.profile.ProfileViewModel
import com.diplom.food_visor.ui.screen.result.ResultViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { CompositionParser() }
    single { FuzzyRiskEngine() }
    single { ScanStore() }
    single { TesseractHelper(androidContext()) }
    single { AllergenDetector(androidContext()) }
    single { MetricsLogger(androidContext()) }

    single { ParseCompositionUseCase(get(), get()) }
    single { AssessRiskUseCase(get(), get(), get()) }
    single { GetUserProfileUseCase(get()) }
    single { UpdateUserProfileUseCase(get()) }
    single { SaveScanHistoryUseCase(get()) }
    single { GetScanHistoryUseCase(get()) }

    viewModel { CameraViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { ResultViewModel(get()) }
    viewModel { ProfileViewModel(get(), get()) }
    viewModel { HistoryViewModel(get(), get()) }
}
