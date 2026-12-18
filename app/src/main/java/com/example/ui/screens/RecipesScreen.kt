package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CapiloraCatalog
import com.example.data.model.FavoriteItemType
import com.example.ui.components.CapiloraEmptyCard
import com.example.ui.components.CategoryBadge
import com.example.ui.components.FavoriteIconButton
import com.example.ui.components.SectionHeader

@Composable
fun RecipesScreen(
    favoriteIds: Set<String>,
    isPremiumUser: Boolean,
    dataSaverEnabled: Boolean,
    onToggleFavorite: (String, FavoriteItemType, String, String, String, Boolean) -> Unit,
    onAddRecipeToProtocol: (String, String) -> Unit,
    onNavigatePremium: () -> Unit
) {
    val categories = listOf("Todas", "Crescimento", "Nutrição", "Hidratação", "Detox")
    val tierFilters = listOf("Todas", "Gratuitas", "Premium")

    var selectedCategory by remember { mutableStateOf("Todas") }
    var selectedTier by remember { mutableStateOf("Todas") }
    var searchQuery by remember { mutableStateOf("") }
    var expandedRecipeId by remember { mutableStateOf<String?>(CapiloraCatalog.recipes.first().id) }

    val filtered = remember(selectedCategory, selectedTier, searchQuery) {
        CapiloraCatalog.recipes.filter { recipe ->
            val matchesCat = selectedCategory == "Todas" || recipe.category == selectedCategory
            val matchesTier = when (selectedTier) {
                "Gratuitas" -> !recipe.premiumOnly
                "Premium" -> recipe.premiumOnly
                else -> true
            }
            val matchesQuery = searchQuery.isBlank() ||
                recipe.title.contains(searchQuery, ignoreCase = true) ||
                recipe.benefit.contains(searchQuery, ignoreCase = true) ||
                recipe.ingredients.any { it.contains(searchQuery, ignoreCase = true) }
            matchesCat && matchesTier && matchesQuery
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Receitas Naturais",
                subtitle = "Guia completo: ingredientes, materiais, preparo, uso, frequência e precauções"
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recipes_search_input"),
                placeholder = { Text("Pesquisar gengibre, babosa, abacate, argila...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(50)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("recipe_cat_$cat")
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tierFilters) { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(tier) },
                            modifier = Modifier.testTag("recipe_tier_$tier")
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                CapiloraEmptyCard(
                    title = "Nenhuma receita encontrada",
                    message = "Experimenta limpar a pesquisa ou selecionar outra categoria."
                )
            }
        }

        items(filtered, key = { it.id }) { recipe ->
            val isFav = favoriteIds.contains(recipe.id)
            val isExpanded = expandedRecipeId == recipe.id
            val isLocked = recipe.premiumOnly && !isPremiumUser

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recipe_card_${recipe.id}"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    if (!dataSaverEnabled || isExpanded) {
                        Image(
                            painter = painterResource(id = recipe.imageRes),
                            contentDescription = recipe.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(164.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryBadge(label = recipe.category)
                                CategoryBadge(
                                    label = if (recipe.premiumOnly) "Premium" else "Gratuita",
                                    containerColor = if (recipe.premiumOnly) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                    contentColor = if (recipe.premiumOnly) {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    }
                                )
                            }
                            FavoriteIconButton(
                                isFavorite = isFav,
                                onToggle = {
                                    onToggleFavorite(
                                        recipe.id,
                                        FavoriteItemType.RECEITA,
                                        recipe.title,
                                        recipe.benefit,
                                        recipe.category,
                                        isFav
                                    )
                                },
                                testTag = "fav_recipe_${recipe.id}"
                            )
                        }

                        Text(text = recipe.title, style = MaterialTheme.typography.titleLarge)

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AccessTime,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = recipe.durationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.EventRepeat,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = recipe.frequencyLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = recipe.benefit,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    expandedRecipeId = if (isExpanded) null else recipe.id
                                }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isExpanded) "Ocultar ficha completa" else "Abrir ficha completa da receita",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                if (isLocked) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.tertiary
                                                )
                                                Text(
                                                    text = "Receita Exclusiva Capilora Premium",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = "Ativa o plano Premium para desbloquear ingredientes completos, modo de preparação, utilização e cuidados desta fórmula.",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Button(
                                                onClick = onNavigatePremium,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp),
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text("Ver Planos Premium")
                                            }
                                        }
                                    }
                                } else {
                                    RecipeSectionList(title = "Ingredientes", items = recipe.ingredients)
                                    RecipeSectionList(title = "Materiais necessários", items = recipe.materials)

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Modo de preparação",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        recipe.steps.forEachIndexed { idx, step ->
                                            Text(
                                                text = "${idx + 1}. $step",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Modo de utilização",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = recipe.usageInstructions,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Frequência recomendada",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = recipe.frequencyLabel,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "Benefícios educativos",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        recipe.educationalBenefits.forEach { ben ->
                                            Row(
                                                verticalAlignment = Alignment.Top,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier
                                                        .padding(top = 2.dp)
                                                        .size(15.dp)
                                                )
                                                Text(text = ben, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }

                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.WarningAmber,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Precauções",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            recipe.precautions.forEach { p ->
                                                Text(text = "• $p", style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = { onAddRecipeToProtocol(recipe.title, recipe.benefit) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("add_recipe_protocol_${recipe.id}"),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text("Adicionar ao Meu Protocolo")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeSectionList(title: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.secondary
        )
        items.forEach { entry ->
            Text(text = "• $entry", style = MaterialTheme.typography.bodySmall)
        }
    }
}
