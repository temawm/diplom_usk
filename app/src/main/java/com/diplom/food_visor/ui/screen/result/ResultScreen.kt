package com.diplom.food_visor.ui.screen.result

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.diplom.food_visor.domain.model.Ingredient
import com.diplom.food_visor.domain.model.RiskLevel
import com.diplom.food_visor.ui.component.AllergenOrange
import com.diplom.food_visor.ui.component.IngredientCard
import com.diplom.food_visor.ui.component.toColor
import com.diplom.food_visor.ui.component.toLabel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    onBack: () -> Unit,
    viewModel: ResultViewModel = koinViewModel()
) {
    val result by viewModel.result.collectAsState()
    val ingredients = result?.ingredients ?: emptyList()

    val overallRisk = when {
        ingredients.any { it.riskLevel == RiskLevel.HIGH } -> RiskLevel.HIGH
        ingredients.any { it.riskLevel == RiskLevel.MODERATE } -> RiskLevel.MODERATE
        else -> RiskLevel.LOW
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Результат сканирования") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        if (ingredients.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔍", style = MaterialTheme.typography.displayMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Ингредиенты не определены",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Попробуйте отсканировать ещё раз",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OverallRiskCard(risk = overallRisk, total = ingredients.size)
                    Spacer(modifier = Modifier.height(4.dp))
                    RiskSummaryRow(ingredients = ingredients)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ингредиенты (${ingredients.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                items(ingredients) { ingredient ->
                    IngredientCard(ingredient = ingredient)
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    RawOcrSection(rawText = result?.rawText ?: "")
                }
            }
        }
    }
}

@Composable
private fun RawOcrSection(rawText: String) {
    if (rawText.isBlank()) return
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Исходный текст OCR",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "Свернуть" else "Развернуть",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AnimatedVisibility(visible = expanded) {
            Text(
                text = rawText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            )
        }
    }
}

@Composable
private fun OverallRiskCard(risk: RiskLevel, total: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(risk.toColor().copy(alpha = 0.12f))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(risk.toColor()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (risk) {
                        RiskLevel.LOW -> "✓"
                        RiskLevel.MODERATE -> "!"
                        RiskLevel.HIGH -> "✕"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.padding(start = 16.dp)) {
                Text(
                    text = when (risk) {
                        RiskLevel.LOW -> "Состав безопасен"
                        RiskLevel.MODERATE -> "Есть компоненты для внимания"
                        RiskLevel.HIGH -> "Обнаружены опасные вещества"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Общий риск: ${risk.toLabel().lowercase()} • $total ингредиентов",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RiskSummaryRow(ingredients: List<Ingredient>) {
    val high = ingredients.count { it.riskLevel == RiskLevel.HIGH }
    val moderate = ingredients.count { it.riskLevel == RiskLevel.MODERATE }
    val low = ingredients.count { it.riskLevel == RiskLevel.LOW }
    val allergens = ingredients.count { it.isAllergen || it.isBaseAllergen }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RiskCountChip(count = high, label = "Высокий", color = RiskLevel.HIGH.toColor(), modifier = Modifier.weight(1f))
        RiskCountChip(count = moderate, label = "Умеренный", color = RiskLevel.MODERATE.toColor(), modifier = Modifier.weight(1f))
        RiskCountChip(count = low, label = "Низкий", color = RiskLevel.LOW.toColor(), modifier = Modifier.weight(1f))
        RiskCountChip(count = allergens, label = "Аллергены", color = AllergenOrange, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RiskCountChip(count: Int, label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.10f))
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
