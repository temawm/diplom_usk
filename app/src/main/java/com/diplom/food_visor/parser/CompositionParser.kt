package com.diplom.food_visor.parser

class CompositionParser {

    /** Cleans OCR artifacts and normalises bare 3-4 digit numbers to E-code format. */
    fun cleanOcrText(text: String): String =
        text
            // Remove stray closing parens glued to digits: "422)" → "422", "422а)" → "422а"
            .replace(Regex("""(\d[a-zA-Zа-яА-Я]?)\)"""), "$1")
            // Remove stray opening parens glued to digits: "(422" → "422"
            .replace(Regex("""\((\d)"""), "$1")
            // Any standalone 3-4 digit number (not followed by more digits or %) → E-code
            // Covers: "422" → "Е422", "1422" → "Е1422", "422а" → "Е422а"
            .replace(BARE_ECODE_REGEX) { "E${it.groupValues[1]}" }
            // Remove remaining OCR noise characters
            .replace(OCR_ARTIFACTS_REGEX, " ")
            .replace(WHITESPACE_REGEX, " ")
            .trim()

    fun locateCompositionSection(text: String): String? {
        val lower = text.lowercase()

        val startMatch = START_REGEX.find(lower)
        val startIndex = if (startMatch != null) {
            startMatch.range.last + 1
        } else {
            return if (lower.count { it == ',' } >= 2) text.trim() else null
        }

        val endMatch = END_REGEX.find(lower, startIndex)
        val endIndex = endMatch?.range?.first ?: lower.length

        return text.substring(startIndex, minOf(endIndex, text.length))
            .trim()
            .ifBlank { null }
    }

    fun tokenize(section: String): List<String> =
        section
            .replace('\n', ' ')
            .replace('\r', ' ')
            .split(',', ';')
            .map { it.trim() }
            .filter { it.length > 1 }

    fun normalize(token: String): NormalizedToken {
        var text = token.lowercase()
        // Keep suffix lowercase (E262i, E150a) — uppercase only the E prefix
        val eCode = E_CODE_REGEX.find(text)?.value
            ?.let { raw -> "E" + raw.replace(Regex("^[еeЕE]\\s*"), "") }
        text = text
            .replace(E_CODE_REGEX, "")
            .replace(PERCENTAGE_REGEX, "")
            .replace(SPECIAL_CHARS_REGEX, " ")
            .replace(WHITESPACE_REGEX, " ")
            .trim()
            .normalizeRuAdjectives()
        return NormalizedToken(text = text, eCode = eCode)
    }

    companion object {
        private val START_REGEX = Regex(
            """(состав\s*продукта|состав|ингредиенты|ingredients|содержит)\s*[:\-—]?\s*"""
        )

        private val END_REGEX = Regex(
            """(пищевая\s*ценность|энергетическая\s*ценность|хранить\s*при|хранить|срок\s*годности|изготовитель|произведено|nutrition\s*facts|условия\s*хранения|масса\s*нетто|белки|жиры[\s,]|углеводы|калорийность|аллерген)"""
        )

        private val E_CODE_REGEX = Regex(
            """[еe]\s*\d{3,4}[a-zа-я]?""",
            RegexOption.IGNORE_CASE
        )

        private val PERCENTAGE_REGEX = Regex("""\d+[,.]?\d*\s*%""")
        private val SPECIAL_CHARS_REGEX = Regex("""[*•()\[\]{}]""")
        private val WHITESPACE_REGEX = Regex("""\s+""")
        private val OCR_ARTIFACTS_REGEX = Regex("""[|©®™@#$^~`<>]""")

        // Standalone 3-4 digit number, not preceded by letter/digit, not followed by digit or %
        private val BARE_ECODE_REGEX = Regex(
            """(?<![еeЕEа-яА-Яa-zA-Z\d])(\d{3,4}[a-zA-Zа-яА-Я]?)(?![\d%])"""
        )
    }
}

// Russian adjective genitive endings → nominative masculine
// черного→черный, белого→белый, молотого→молотый, свежего→свежий
private val GENITIVE_HARD = Regex("""([а-яё]{2,})ого\b""")
private val GENITIVE_SOFT = Regex("""([а-яё]{2,})его\b""")

private fun String.normalizeRuAdjectives(): String =
    replace(GENITIVE_HARD) { it.groupValues[1] + "ый" }
        .replace(GENITIVE_SOFT) { it.groupValues[1] + "ий" }
