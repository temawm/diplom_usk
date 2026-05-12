package com.diplom.food_visor.ui.screen.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.diplom.food_visor.data.AllergenDetector
import com.diplom.food_visor.domain.model.BaseAllergen
import org.koin.compose.koinInject
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
    allergenDetector: AllergenDetector = koinInject()
) {
    val profile by viewModel.profile.collectAsState()
    var allergenInput by remember { mutableStateOf("") }
    var sensitivityInput by remember { mutableStateOf("") }
    var allergenSearch by remember { mutableStateOf("") }
    var expandedGroups by remember { mutableStateOf(setOf<String>()) }

    val userAllergenSet = profile.allergens.map { it.lowercase() }.toSet()

    val filteredBySearch = remember(allergenSearch, allergenDetector.allergens) {
        if (allergenSearch.isBlank()) allergenDetector.allergens
        else {
            val q = allergenSearch.lowercase()
            allergenDetector.allergens.filter { it.name.contains(q) || it.group.lowercase().contains(q) }
        }
    }

    val groupedFiltered: Map<String, List<BaseAllergen>> = remember(filteredBySearch) {
        filteredBySearch.groupBy { it.group }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мой профиль") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Allergens ─────────────────────────────────────────────────────
            Text(
                text = "Аллергены",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
            Text(
                text = "Ингредиент будет автоматически помечен как высокий риск",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            AddItemRow(
                value = allergenInput,
                onValueChange = { allergenInput = it },
                label = "Добавить аллерген вручную",
                onAdd = {
                    val t = allergenInput.trim()
                    if (t.isNotBlank()) { viewModel.addAllergen(t); allergenInput = "" }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (profile.allergens.isEmpty()) {
                EmptyHint("Аллергены не добавлены")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    profile.allergens.forEach { allergen ->
                        ProfileItem(
                            name = allergen,
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                            onDelete = { viewModel.removeAllergen(allergen) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Predefined allergen picker ────────────────────────────────────
            Text(
                text = "Список EU аллергенов",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            OutlinedTextField(
                value = allergenSearch,
                onValueChange = { allergenSearch = it },
                label = { Text("Поиск по аллергенам") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            groupedFiltered.entries.sortedBy { it.key }.forEach { (group, items) ->
                val isExpanded = group in expandedGroups || allergenSearch.isNotBlank()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = group,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    if (allergenSearch.isBlank()) {
                        IconButton(
                            onClick = {
                                expandedGroups = if (isExpanded)
                                    expandedGroups - group
                                else
                                    expandedGroups + group
                            }
                        ) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp
                                              else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                AnimatedVisibility(visible = isExpanded) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        items.forEach { allergen ->
                            val selected = allergen.name.lowercase() in userAllergenSet
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (selected) viewModel.removeAllergen(allergen.name)
                                    else viewModel.addAllergen(allergen.name)
                                },
                                label = { Text(allergen.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // ── Sensitivities ─────────────────────────────────────────────────
            Text(
                text = "Чувствительности",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Ингредиенты и их производные повышают оценку риска через нечёткую логику",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            AddItemRow(
                value = sensitivityInput,
                onValueChange = { sensitivityInput = it },
                label = "Добавить чувствительность",
                onAdd = {
                    val t = sensitivityInput.trim()
                    if (t.isNotBlank()) { viewModel.addSensitivity(t); sensitivityInput = "" }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (profile.sensitivities.isEmpty()) {
                EmptyHint("Чувствительности не добавлены")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    profile.sensitivities.forEach { sensitivity ->
                        ProfileItem(
                            name = sensitivity,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            onDelete = { viewModel.removeSensitivity(sensitivity) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AddItemRow(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    onAdd: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(onClick = onAdd) {
            Icon(Icons.Default.Add, contentDescription = "Добавить")
        }
    }
}

@Composable
private fun ProfileItem(
    name: String,
    containerColor: Color,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Удалить",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
    )
}
