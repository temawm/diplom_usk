package com.diplom.food_visor.domain.usecase

import com.diplom.food_visor.domain.model.Ingredient
import com.diplom.food_visor.domain.model.RiskLevel
import com.diplom.food_visor.domain.repository.IngredientRepository
import com.diplom.food_visor.parser.CompositionParser
import com.diplom.food_visor.parser.LevenshteinMatcher

class ParseCompositionUseCase(
    private val parser: CompositionParser,
    private val ingredientRepository: IngredientRepository
) {
    suspend operator fun invoke(rawText: String): List<Ingredient> {
        val cleaned = parser.cleanOcrText(rawText)
        val section = parser.locateCompositionSection(cleaned) ?: return emptyList()
        if (section.isBlank()) return emptyList()

        val allIngredients = ingredientRepository.findAll()

        data class Tagged(val text: String, val subSection: String)
        data class TokenResult(val ingredient: Ingredient, val fromECode: Boolean)

        // Split into tokens, detect sub-section markers like "экстракты:", tag each token
        val rawTokens = parser.tokenize(section)
        val tagged = mutableListOf<Tagged>()
        var currentSection = ""
        for (token in rawTokens) {
            val m = SUBSECTION_REGEX.find(token.lowercase().trim())
            if (m != null && m.range.first == 0) {
                currentSection = m.groupValues[1].trim()
                    .replaceFirstChar { it.uppercase() }
                // Text after the "keyword:" part is the first ingredient in that sub-section
                val rest = token.substring(m.range.last + 1).trim()
                if (rest.isNotBlank()) tagged.add(Tagged(rest, currentSection))
            } else {
                tagged.add(Tagged(token, currentSection))
            }
        }

        val tokens = tagged.distinctBy { it.text }
        if (tokens.isEmpty()) return emptyList()

        val mapped = tokens.map { (tokenText, subSection) ->
            val normalized = parser.normalize(tokenText)

            // 1. Точное совпадение по E-коду (с fallback на родительский код: E262i → E262)
            normalized.eCode?.let { eCode ->
                ingredientRepository.findByECode(eCode)
                    ?: run {
                        val parent = eCode.replace(Regex("[a-z]+$"), "")
                        if (parent != eCode) ingredientRepository.findByECode(parent) else null
                    }
                    ?: Ingredient(
                        nameRu = eCode,
                        eCode = eCode,
                        category = "Пищевая добавка",
                        description = "E-код не найден в базе данных.",
                        baseRisk = 0.3f,
                        isUnknownECode = true,
                        subSection = subSection,
                        riskLevel = RiskLevel.LOW
                    )
            }?.let { return@map TokenResult(it.copy(subSection = subSection), fromECode = true) }

            // 2. Точное совпадение по названию
            ingredientRepository.findByName(normalized.text)
                ?.let { return@map TokenResult(it.copy(subSection = subSection), fromECode = false) }

            // 2.5. Substring match — ловит "масло подсолнечное нерафинированное" → "масло подсолнечное"
            val normText = normalized.text
            val subMatch = allIngredients.firstOrNull { ing ->
                val ingName = ing.nameRu.lowercase()
                val ratio = normText.length.toFloat() / ingName.length.coerceAtLeast(1)
                ratio > 0.4f && (ingName.contains(normText) || normText.contains(ingName))
            }
            if (subMatch != null) return@map TokenResult(subMatch.copy(subSection = subSection), fromECode = false)

            // 3. Нечёткое совпадение по Левенштейну — только для токенов ≥ 3 символов
            if (normalized.text.length < 3)
                return@map TokenResult(
                    Ingredient(nameRu = tokenText.trim(), subSection = subSection, riskLevel = RiskLevel.LOW),
                    fromECode = false
                )

            val best = allIngredients.maxByOrNull { ingredient ->
                maxOf(
                    LevenshteinMatcher.similarity(normalized.text, ingredient.nameRu.lowercase()),
                    if (ingredient.nameLat.isNotEmpty())
                        LevenshteinMatcher.similarity(normalized.text, ingredient.nameLat.lowercase())
                    else 0f
                )
            }
            val bestSim = best?.let { ingredient ->
                maxOf(
                    LevenshteinMatcher.similarity(normalized.text, ingredient.nameRu.lowercase()),
                    if (ingredient.nameLat.isNotEmpty())
                        LevenshteinMatcher.similarity(normalized.text, ingredient.nameLat.lowercase())
                    else 0f
                )
            } ?: 0f

            val resolved = if (bestSim >= LevenshteinMatcher.THRESHOLD) best!!.copy(subSection = subSection)
                           else Ingredient(nameRu = tokenText.trim(), subSection = subSection, riskLevel = RiskLevel.LOW)
            TokenResult(resolved, fromECode = false)
        }

        // Deduplicate: prefer E-code token over name token for same DB ingredient
        val preferred = mutableMapOf<String, TokenResult>()
        for (tr in mapped) {
            val key = if (tr.ingredient.id > 0) "id:${tr.ingredient.id}"
                      else "name:${tr.ingredient.nameRu}"
            val existing = preferred[key]
            if (existing == null || (tr.fromECode && !existing.fromECode)) {
                preferred[key] = tr
            }
        }
        val seen = mutableSetOf<String>()
        return mapped
            .filter { tr ->
                val key = if (tr.ingredient.id > 0) "id:${tr.ingredient.id}"
                          else "name:${tr.ingredient.nameRu}"
                val pref = preferred[key]
                if (key !in seen && tr == pref) { seen.add(key); true } else false
            }
            .map { it.ingredient }
            .filter { ing -> ing.id > 0 || ing.isUnknownECode || isLikelyIngredient(ing.nameRu) }
    }

    private fun isLikelyIngredient(name: String): Boolean {
        val letters = name.count { it.isLetter() }
        return letters >= 4 && name.all { it.isLetter() || it == ' ' || it == '-' || it == '.' }
    }

    companion object {
        // Matches sub-section headers like "экстракты:", "специи:", "ароматизаторы:" at token start
        private val SUBSECTION_REGEX = Regex(
            """(экстракт[ыа]?|специи|пряности|ароматизатор[ы]?|красители?|консерванты?|подсластители?|антиокислители?|эмульгаторы?|стабилизаторы?)\s*:""",
            RegexOption.IGNORE_CASE
        )
    }
}
