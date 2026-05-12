package com.diplom.food_visor.data.db

import android.content.Context
import com.diplom.food_visor.data.db.dao.IngredientDao
import com.diplom.food_visor.data.db.entity.IngredientEntity
import org.json.JSONArray

class DatabaseInitializer(
    private val context: Context,
    private val ingredientDao: IngredientDao
) {
    suspend fun initIfEmpty() {
        val prefs = context.getSharedPreferences("fv_prefs", Context.MODE_PRIVATE)
        if (prefs.getInt("db_version", 0) >= DB_VERSION) return

        ingredientDao.deleteAll()

        val json = context.assets.open("ecodes.json").bufferedReader().readText()
        val array = JSONArray(json)
        val entities = (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            IngredientEntity(
                nameRu = obj.getString("nameRu"),
                nameLat = obj.optString("nameLat", ""),
                eCode = obj.optString("eCode").takeIf { it.isNotBlank() && it != "null" },
                category = obj.optString("category", ""),
                description = obj.optString("description", ""),
                baseRisk = obj.getDouble("baseRisk").toFloat()
            )
        }
        ingredientDao.insertAll(entities)
        prefs.edit().putInt("db_version", DB_VERSION).apply()
    }

    companion object {
        private const val DB_VERSION = 4
    }
}
