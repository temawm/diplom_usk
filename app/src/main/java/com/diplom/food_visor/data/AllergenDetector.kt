package com.diplom.food_visor.data

import android.content.Context
import com.diplom.food_visor.domain.model.BaseAllergen
import org.json.JSONArray

class AllergenDetector(context: Context) {

    val allergens: List<BaseAllergen> = loadAllergens(context)

    fun detect(ingredientName: String): Boolean =
        findMatching(ingredientName).isNotEmpty()

    fun findMatching(ingredientName: String): List<BaseAllergen> {
        val lower = ingredientName.lowercase()
        return allergens.filter { allergen ->
            allergen.stems.any { stem -> lower.contains(stem) }
        }
    }

    /** Returns all distinct group names, sorted alphabetically. */
    val groups: List<String> by lazy {
        allergens.map { it.group }.distinct().sorted()
    }

    /** Returns allergens belonging to a specific group. */
    fun byGroup(group: String): List<BaseAllergen> =
        allergens.filter { it.group == group }

    private fun loadAllergens(context: Context): List<BaseAllergen> {
        val json = context.assets.open("allergens.json").bufferedReader().readText()
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            val stemsArray = obj.getJSONArray("stems")
            BaseAllergen(
                name = obj.getString("name"),
                group = obj.getString("group"),
                stems = (0 until stemsArray.length()).map { stemsArray.getString(it) }
            )
        }
    }
}
