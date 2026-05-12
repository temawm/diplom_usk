package com.diplom.food_visor.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.diplom.food_visor.data.db.dao.IngredientDao
import com.diplom.food_visor.data.db.dao.ScanHistoryDao
import com.diplom.food_visor.data.db.dao.UserAllergenDao
import com.diplom.food_visor.data.db.dao.UserSensitivityDao
import com.diplom.food_visor.data.db.entity.IngredientEntity
import com.diplom.food_visor.data.db.entity.ScanHistoryEntity
import com.diplom.food_visor.data.db.entity.UserAllergenEntity
import com.diplom.food_visor.data.db.entity.UserSensitivityEntity

@Database(
    entities = [
        IngredientEntity::class,
        UserAllergenEntity::class,
        UserSensitivityEntity::class,
        ScanHistoryEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ingredientDao(): IngredientDao
    abstract fun userAllergenDao(): UserAllergenDao
    abstract fun userSensitivityDao(): UserSensitivityDao
    abstract fun scanHistoryDao(): ScanHistoryDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `user_sensitivity` " +
                    "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `scan_history` " +
                    "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`timestamp` INTEGER NOT NULL, " +
                    "`ingredientCount` INTEGER NOT NULL, " +
                    "`highRiskCount` INTEGER NOT NULL, " +
                    "`moderateRiskCount` INTEGER NOT NULL, " +
                    "`ingredientsJson` TEXT NOT NULL, " +
                    "`rawText` TEXT NOT NULL)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `scan_history` ADD COLUMN `allergenCount` INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `scan_history` ADD COLUMN `unknownCount` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `scan_history` ADD COLUMN `ocrConfidence` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `scan_history` ADD COLUMN `scanDurationMs` INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
