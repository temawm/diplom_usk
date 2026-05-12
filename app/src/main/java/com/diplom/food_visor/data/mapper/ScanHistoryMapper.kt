package com.diplom.food_visor.data.mapper

import com.diplom.food_visor.data.db.entity.ScanHistoryEntity
import com.diplom.food_visor.domain.model.HistoryScanItem
import com.diplom.food_visor.domain.model.Ingredient
import com.diplom.food_visor.domain.model.RiskLevel
import com.diplom.food_visor.domain.model.ScanResult
import org.json.JSONArray
import org.json.JSONObject

fun ScanResult.toHistoryEntity(): ScanHistoryEntity = ScanHistoryEntity(
    timestamp = System.currentTimeMillis(),
    ingredientCount = ingredients.size,
    highRiskCount = ingredients.count { it.riskLevel == RiskLevel.HIGH },
    moderateRiskCount = ingredients.count { it.riskLevel == RiskLevel.MODERATE },
    allergenCount = ingredients.count { it.isAllergen || it.isBaseAllergen },
    unknownCount = ingredients.count { it.id == 0L },
    ocrConfidence = ocrConfidence.toFloat(),
    scanDurationMs = scanDurationMs,
    ingredientsJson = ingredientsToJson(ingredients),
    rawText = rawText
)

fun ScanHistoryEntity.toHistoryScanItem(): HistoryScanItem = HistoryScanItem(
    id = id,
    timestamp = timestamp,
    ingredientCount = ingredientCount,
    highRiskCount = highRiskCount,
    moderateRiskCount = moderateRiskCount,
    allergenCount = allergenCount,
    ingredients = ingredientsFromJson(ingredientsJson),
    rawText = rawText
)


private fun ingredientsToJson(ingredients: List<Ingredient>): String {
    val arr = JSONArray()
    ingredients.forEach { ing ->
        arr.put(JSONObject().apply {
            put("nameRu", ing.nameRu)
            put("nameLat", ing.nameLat)
            put("eCode", ing.eCode ?: "")
            put("category", ing.category)
            put("description", ing.description)
            put("baseRisk", ing.baseRisk.toDouble())
            put("isAllergen", ing.isAllergen)
            put("isBaseAllergen", ing.isBaseAllergen)
            put("isUnknownECode", ing.isUnknownECode)
            put("subSection", ing.subSection)
            put("riskLevel", ing.riskLevel.name)
        })
    }
    return arr.toString()
}

private fun ingredientsFromJson(json: String): List<Ingredient> {
    if (json.isBlank()) return emptyList()
    return try {
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Ingredient(
                nameRu = o.getString("nameRu"),
                nameLat = o.optString("nameLat", ""),
                eCode = o.optString("eCode", "").ifEmpty { null },
                category = o.optString("category", ""),
                description = o.optString("description", ""),
                baseRisk = o.optDouble("baseRisk", 0.0).toFloat(),
                isAllergen = o.optBoolean("isAllergen", false),
                isBaseAllergen = o.optBoolean("isBaseAllergen", false),
                isUnknownECode = o.optBoolean("isUnknownECode", false),
                subSection = o.optString("subSection", ""),
                riskLevel = runCatching {
                    RiskLevel.valueOf(o.optString("riskLevel", RiskLevel.LOW.name))
                }.getOrDefault(RiskLevel.LOW)
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}
