package com.diplom.food_visor.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val ingredientCount: Int,
    val highRiskCount: Int,
    val moderateRiskCount: Int,
    val allergenCount: Int,
    val unknownCount: Int,
    val ocrConfidence: Float,
    val scanDurationMs: Long,
    val ingredientsJson: String,
    val rawText: String
)
