package com.diplom.food_visor.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diplom.food_visor.domain.model.Ingredient

@Composable
fun IngredientCard(ingredient: Ingredient, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }

    val cardBg = if (ingredient.isUnknownECode)
        Color(0xFF9E9E9E).copy(alpha = 0.10f)
    else
        ingredient.riskLevel.toColor().copy(alpha = 0.08f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ingredient.nameRu.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (ingredient.isUnknownECode)
                            MaterialTheme.colorScheme.onSurfaceVariant
                        else
                            MaterialTheme.colorScheme.onSurface
                    )
                    if (!ingredient.eCode.isNullOrBlank()) {
                        Text(
                            text = ingredient.eCode,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (ingredient.subSection.isNotBlank()) {
                        Text(
                            text = ingredient.subSection,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (ingredient.isUnknownECode) {
                    UnknownECodeBadge()
                } else {
                    if (ingredient.isAllergen || ingredient.isBaseAllergen) {
                        AllergenBadge(isPersonal = ingredient.isAllergen)
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    RiskBadge(riskLevel = ingredient.riskLevel)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    if (ingredient.isUnknownECode) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Код не найден в базе данных",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        if (ingredient.category.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = ingredient.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (ingredient.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ingredient.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (ingredient.isAllergen) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Входит в список ваших аллергенов",
                                style = MaterialTheme.typography.labelSmall,
                                color = ingredient.riskLevel.toColor(),
                                fontWeight = FontWeight.Medium
                            )
                        } else if (ingredient.isBaseAllergen) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Потенциальный аллерген (EU список)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF8A6200),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

internal val AllergenOrange = Color(0xFFF9A825)

@Composable
private fun UnknownECodeBadge() {
    Box(
        modifier = Modifier
            .background(Color(0xFF9E9E9E), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = "Нет данных",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AllergenBadge(isPersonal: Boolean) {
    val bgColor = if (isPersonal) Color(0xFFF44336) else AllergenOrange
    val textColor = if (isPersonal) Color.White else Color(0xFF4A3000)
    val label = "Аллерген"
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
