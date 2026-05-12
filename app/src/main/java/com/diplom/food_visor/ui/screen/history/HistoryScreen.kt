package com.diplom.food_visor.ui.screen.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.diplom.food_visor.domain.model.HistoryScanItem
import com.diplom.food_visor.domain.model.RiskLevel
import com.diplom.food_visor.ui.component.AllergenOrange
import com.diplom.food_visor.ui.component.toColor
import com.diplom.food_visor.ui.component.toLabel
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onScanClick: () -> Unit,
    viewModel: HistoryViewModel = koinViewModel()
) {
    val history by viewModel.history.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("История сканирований") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📋", style = MaterialTheme.typography.displayMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "История пуста",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Отсканируйте первый продукт",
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(history) { item ->
                    HistoryCard(
                        item = item,
                        onClick = {
                            viewModel.loadScan(item)
                            onScanClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryCard(item: HistoryScanItem, onClick: () -> Unit) {
    val overallRisk = when {
        item.highRiskCount > 0 -> RiskLevel.HIGH
        item.moderateRiskCount > 0 -> RiskLevel.MODERATE
        else -> RiskLevel.LOW
    }
    val dateStr = remember(item.timestamp) {
        val dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(item.timestamp), ZoneId.systemDefault())
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").format(dt)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(overallRisk.toColor()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = when (overallRisk) {
                    RiskLevel.LOW -> "✓"
                    RiskLevel.MODERATE -> "!"
                    RiskLevel.HIGH -> "✕"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.ui.graphics.Color.White
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dateStr,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${item.ingredientCount} ингредиентов • риск: ${overallRisk.toLabel().lowercase()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val parts = buildList {
                if (item.highRiskCount > 0) add(item.highRiskCount to "высокий")
                if (item.moderateRiskCount > 0) add(item.moderateRiskCount to "умеренный")
            }
            if (parts.isNotEmpty()) {
                Text(
                    text = parts.joinToString(" • ") { (n, label) -> "$n $label" },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.highRiskCount > 0) RiskLevel.HIGH.toColor() else RiskLevel.MODERATE.toColor()
                )
            }
            if (item.allergenCount > 0) {
                Text(
                    text = "${item.allergenCount} аллерген${allergenSuffix(item.allergenCount)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AllergenOrange
                )
            }
        }
    }
}

@Composable
private fun remember(key: Long, calculation: () -> String): String {
    return androidx.compose.runtime.remember(key) { calculation() }
}

private fun allergenSuffix(n: Int): String = when {
    n % 100 in 11..19 -> "ов"
    n % 10 == 1 -> ""
    n % 10 in 2..4 -> "а"
    else -> "ов"
}
