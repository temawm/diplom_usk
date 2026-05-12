package com.diplom.food_visor.fuzzy

object MembershipFunction {

    // Strict bounds so x=a and x=d hit the flat-top/plateau, not the zero region.
    fun trapezoid(x: Float, a: Float, b: Float, c: Float, d: Float): Float = when {
        x < a || x > d -> 0f
        x in b..c -> 1f
        x < b -> (x - a) / (b - a)
        else -> (d - x) / (d - c)
    }

    fun triangle(x: Float, a: Float, b: Float, c: Float): Float = when {
        x <= a || x >= c -> 0f
        x <= b -> (x - a) / (b - a)
        else -> (c - x) / (c - b)
    }

    // Base risk membership functions
    fun lowRisk(x: Float) = trapezoid(x, 0f, 0f, 0.25f, 0.45f)
    fun moderateRisk(x: Float) = triangle(x, 0.3f, 0.5f, 0.7f)
    fun highRisk(x: Float) = trapezoid(x, 0.55f, 0.75f, 1f, 1f)

    // Profile match membership functions
    fun noMatch(x: Float) = trapezoid(x, 0f, 0f, 0.1f, 0.3f)
    fun partialMatch(x: Float) = triangle(x, 0.2f, 0.5f, 0.8f)
    fun fullMatch(x: Float) = trapezoid(x, 0.7f, 0.9f, 1f, 1f)
}
