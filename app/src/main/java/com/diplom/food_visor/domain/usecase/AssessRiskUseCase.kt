package com.diplom.food_visor.domain.usecase

import com.diplom.food_visor.data.AllergenDetector
import com.diplom.food_visor.domain.model.Ingredient
import com.diplom.food_visor.domain.model.RiskLevel
import com.diplom.food_visor.domain.repository.UserProfileRepository
import com.diplom.food_visor.fuzzy.FuzzyRiskEngine
import kotlinx.coroutines.flow.first

class AssessRiskUseCase(
    private val fuzzyRiskEngine: FuzzyRiskEngine,
    private val userProfileRepository: UserProfileRepository,
    private val allergenDetector: AllergenDetector
) {
    suspend operator fun invoke(ingredients: List<Ingredient>): List<Ingredient> {
        val profile = userProfileRepository.getProfile().first()
        val allergenSet = profile.allergens.map { it.lowercase() }.toSet()
        val sensitivitySet = profile.sensitivities.map { it.lowercase() }.toSet()

        return ingredients.map { ingredient ->
            val nameNorm = ingredient.nameRu.lowercase()
            val isAllergen = allergenSet.any { it in nameNorm }
            val isBaseAllergen = allergenDetector.detect(nameNorm)
            val riskLevel = if (isAllergen) {
                RiskLevel.HIGH
            } else {
                fuzzyRiskEngine.assess(
                    baseRisk = ingredient.baseRisk,
                    profileMatch = computeProfileMatch(nameNorm, sensitivitySet)
                )
            }
            ingredient.copy(
                isAllergen = isAllergen,
                isBaseAllergen = isBaseAllergen,
                riskLevel = riskLevel
            )
        }
    }

    /**
     * Returns:
     *   1.0 — ingredient name directly contains a sensitivity term
     *   0.5 — ingredient is a known derivative of a user sensitivity
     *   0.0 — no relation to user's sensitivity profile
     */
    private fun computeProfileMatch(ingredientName: String, sensitivitySet: Set<String>): Float {
        if (sensitivitySet.isEmpty()) return 0f
        if (sensitivitySet.any { it in ingredientName }) return 1f
        val hasDerivative = sensitivitySet.any { sensitivity ->
            DERIVATIVES[sensitivity]?.any { it in ingredientName } == true
        }
        return if (hasDerivative) 0.5f else 0f
    }

    companion object {
        // Derivative terms for common allergens — enables partial profile match for unlabelled derivatives
        private val DERIVATIVES: Map<String, List<String>> = mapOf(
            "молоко"       to listOf("лактоза", "казеин", "сыворотка", "лактальбумин", "сливки", "творог", "кефир", "йогурт", "ряженка", "пахта"),
            "яйцо"         to listOf("яичный", "альбумин", "лизоцим", "овомуцин"),
            "яйца"         to listOf("яичный", "альбумин", "лизоцим", "овомуцин"),
            "пшеница"      to listOf("глютен", "клейковина", "крахмал пшеничный", "манка"),
            "глютен"       to listOf("пшеница", "рожь", "ячмень", "солод", "полба"),
            "соя"          to listOf("соевый", "соевый белок", "соевый лецитин", "тофу", "мисо"),
            "арахис"       to listOf("арахисовый", "арахисовое масло"),
            "орех"         to listOf("миндаль", "фундук", "кешью", "грецкий", "пекан", "фисташки"),
            "рыба"         to listOf("рыбный", "анчоус", "тунец", "сардина", "лосось", "треска"),
            "морепродукты" to listOf("краб", "креветки", "лобстер", "мидии", "кальмар"),
            "горчица"      to listOf("горчичный"),
            "кунжут"       to listOf("тахини", "сезам")
        )
    }
}
