package com.diplom.food_visor.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diplom.food_visor.domain.model.RiskLevel

@Composable
fun RiskBadge(riskLevel: RiskLevel, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(riskLevel.toColor(), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = riskLevel.toLabel(),
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

fun RiskLevel.toColor(): Color = when (this) {
    RiskLevel.LOW -> Color(0xFF4CAF50)
    RiskLevel.MODERATE -> Color(0xFFFF9800)
    RiskLevel.HIGH -> Color(0xFFF44336)
}

fun RiskLevel.toLabel(): String = when (this) {
    RiskLevel.LOW -> "Низкий риск"
    RiskLevel.MODERATE -> "Умеренный риск"
    RiskLevel.HIGH -> "Высокий риск"
}
