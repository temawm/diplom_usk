package com.diplom.food_visor

import android.app.Application
import com.diplom.food_visor.data.db.DatabaseInitializer
import com.diplom.food_visor.di.appModule
import com.diplom.food_visor.di.databaseModule
import com.diplom.food_visor.di.repositoryModule
import com.diplom.food_visor.ocr.TesseractHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class FoodVisorApp : Application() {

    private val appScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@FoodVisorApp)
            modules(databaseModule, repositoryModule, appModule)
        }
        appScope.launch {
            get<DatabaseInitializer>().initIfEmpty()
        }
        appScope.launch {
            get<TesseractHelper>().initAsync()
        }
    }
}
