package com.diplom.food_visor.fuzzy

import com.diplom.food_visor.domain.model.RiskLevel

class FuzzyRiskEngine {

    fun assess(baseRisk: Float, profileMatch: Float): RiskLevel {
        val lowB = MembershipFunction.lowRisk(baseRisk)
        val modB = MembershipFunction.moderateRisk(baseRisk)
        val highB = MembershipFunction.highRisk(baseRisk)

        val noM = MembershipFunction.noMatch(profileMatch)
        val parM = MembershipFunction.partialMatch(profileMatch)
        val fulM = MembershipFunction.fullMatch(profileMatch)

        // 9 Mamdani rules: output membership activations
        // Rule format: IF base IS X AND match IS Y THEN result IS Z
        val outLow = maxOf(
            minOf(lowB, noM),    // low + no match → low
            minOf(lowB, parM)    // low + partial → low
        )
        val outModerate = maxOf(
            minOf(lowB, fulM),   // low + full match → moderate
            minOf(modB, noM),    // moderate + no match → moderate
            minOf(modB, parM),   // moderate + partial → moderate
            minOf(highB, noM)    // high + no match → moderate
        )
        val outHigh = maxOf(
            minOf(modB, fulM),   // moderate + full match → high
            minOf(highB, parM),  // high + partial → high
            minOf(highB, fulM)   // high + full match → high
        )

        val rOut = defuzzify(outLow, outModerate, outHigh)

        return when {
            rOut < 0.35f -> RiskLevel.LOW
            rOut < 0.65f -> RiskLevel.MODERATE
            else -> RiskLevel.HIGH
        }
    }

    // Centre of gravity defuzzification over [0, 1] with representative points
    private fun defuzzify(lowAct: Float, modAct: Float, highAct: Float): Float {
        val points = listOf(
            0.17f to lowAct,
            0.50f to modAct,
            0.83f to highAct
        )
        val numerator = points.sumOf { (x, mu) -> (x * mu).toDouble() }.toFloat()
        val denominator = points.sumOf { (_, mu) -> mu.toDouble() }.toFloat()
        return if (denominator == 0f) 0.17f else numerator / denominator
    }
}
