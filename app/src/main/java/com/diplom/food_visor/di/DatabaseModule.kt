package com.diplom.food_visor.di

import androidx.room.Room
import com.diplom.food_visor.data.db.AppDatabase
import com.diplom.food_visor.data.db.DatabaseInitializer
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "food_visor.db"
        )
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4, AppDatabase.MIGRATION_4_5)
            .build()
    }
    single { get<AppDatabase>().ingredientDao() }
    single { get<AppDatabase>().userAllergenDao() }
    single { get<AppDatabase>().userSensitivityDao() }
    single { get<AppDatabase>().scanHistoryDao() }
    single { DatabaseInitializer(androidContext(), get()) }
}
