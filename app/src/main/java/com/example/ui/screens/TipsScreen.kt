package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CapiloraCatalog
import com.example.data.model.CustomHairTip
import com.example.data.model.DailyHairTip
import com.example.data.model.FavoriteItemType
import com.example.data.model.TipCategory
import com.example.ui.components.CapiloraEmptyCard
import com.example.ui.components.CategoryBadge
import com.example.ui.components.FavoriteIconButton
import com.example.ui.components.SectionHeader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TipsScreen(
    favoriteIds: Set<String>,
    customTips: List<CustomHairTip>,
    isPremiumUser: Boolean,
    onToggleFavorite: (String, FavoriteItemType, String, String, String, Boolean) -> Unit,
    onAddCustomTip: (
        title: String,
        category: TipCategory,
        summary: String,
        readMinutes: Int,
        premiumOnly: Boolean,
        actionSteps: List<String>
    ) -> Unit,
    onUpdateCustomTip: (
        tipId: String,
        title: String,
        category: TipCategory,
        summary: String,
        readMinutes: Int,
        premiumOnly: Boolean,
        actionSteps: List<String>
    ) -> Unit,
    onDeleteCustomTip: (String) -> Unit,
    onOpenAiAdvisor: () -> Unit,
    onNavigatePremium: () -> Unit
) {
    val tierFilters = listOf("Todas", "Gratuitas", "Premium", "Minhas Dicas")
    var selectedCategory by remember { mutableStateOf<TipCategory?>(null) }
    var selectedTier by remember { mutableStateOf("Todas") }
    var searchQuery by remember { mutableStateOf("") }

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingTip by remember { mutableStateOf<CustomHairTip?>(null) }

    val customById = remember(customTips) { customTips.associateBy { it.id } }

    val allTips = remember(customTips) {
        val mappedCustom = customTips.map { custom ->
            DailyHairTip(
                id = "custom_tip_${custom.id}",
                title = custom.title,
                category = TipCategory.fromRaw(custom.category),
                readMinutes = custom.readMinutes.coerceIn(1, 30),
                summary = custom.summary,
                actionChecklist = custom.actionSteps,
                premiumOnly = custom.premiumOnly,
                customDocId = custom.id
            )
        }
        mappedCustom + CapiloraCatalog.tips
    }

    val filteredTips = remember(allTips, selectedCategory, selectedTier, searchQuery) {
        allTips.filter { tip ->
            val matchesCategory = selectedCategory == null || tip.category == selectedCategory
            val matchesTier = when (selectedTier) {
                "Gratuitas" -> !tip.premiumOnly
                "Premium" -> tip.premiumOnly
                "Minhas Dicas" -> tip.customDocId != null
                else -> true
            }
            val matchesQuery = searchQuery.isBlank() ||
                tip.title.contains(searchQuery, ignoreCase = true) ||
                tip.summary.contains(searchQuery, ignoreCase = true) ||
                tip.category.label.contains(searchQuery, ignoreCase = true) ||
                tip.actionChecklist.any { it.contains(searchQuery, ignoreCase = true) }
            matchesCategory && matchesTier && matchesQuery
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionHeader(
                        title = "Dicas Capilares",
                        subtitle = "7 pilares essenciais de cuidado e gestão das tuas dicas"
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        editingTip = null
                        showEditorDialog = true
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_tip_button"),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nova Dica")
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tips_search_input"),
                placeholder = { Text("Pesquisar hidratação, tranças, cetim...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(50)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("Todas") },
                            modifier = Modifier.testTag("tip_cat_todas")
                        )
                    }
                    items(TipCategory.entries) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label) },
                            modifier = Modifier.testTag("tip_cat_${category.name}")
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tierFilters) { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(tier) },
                            modifier = Modifier.testTag("tip_tier_$tier")
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAiAdvisor() }
                    .testTag("tips_open_ai_card"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tens uma dúvida específica?",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pergunta à Consultora Capilora IA para orientações educativas adaptadas ao teu perfil.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        if (filteredTips.isEmpty()) {
            item {
                CapiloraEmptyCard(
                    title = "Nenhuma dica encontrada",
                    message = "Altera os filtros ou cria a tua própria dica capilar personalizada."
                )
            }
        }

        items(filteredTips, key = { it.id }) { tip ->
            val isFav = favoriteIds.contains(tip.id)
            val isCustom = tip.customDocId != null
            val isLocked = !isCustom && tip.premiumOnly && !isPremiumUser
            val customModel = tip.customDocId?.let { customById[it] }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tip_card_${tip.id}"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            CategoryBadge(label = tip.category.label)
                            CategoryBadge(
                                label = if (tip.premiumOnly) "Premium" else "Gratuita",
                                containerColor = if (tip.premiumOnly) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                                contentColor = if (tip.premiumOnly) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                }
                            )
                            if (isCustom) {
                                CategoryBadge(
                                    label = "Minha Dica",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (customModel != null) {
                                IconButton(
                                    onClick = {
                                        onUpdateCustomTip(
                                            customModel.id,
                                            customModel.title,
                                            TipCategory.fromRaw(customModel.category),
                                            customModel.summary,
                                            customModel.readMinutes,
                                            !customModel.premiumOnly,
                                            customModel.actionSteps
                                        )
                                    },
                                    modifier = Modifier.testTag("toggle_tier_tip_${customModel.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = if (customModel.premiumOnly) {
                                            "Classificar como gratuita"
                                        } else {
                                            "Classificar como premium"
                                        },
                                        tint = if (customModel.premiumOnly) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingTip = customModel
                                        showEditorDialog = true
                                    },
                                    modifier = Modifier.testTag("edit_tip_${customModel.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Editar dica",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteCustomTip(customModel.id) },
                                    modifier = Modifier.testTag("delete_tip_${customModel.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Remover dica",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            FavoriteIconButton(
                                isFavorite = isFav,
                                onToggle = {
                                    onToggleFavorite(
                                        tip.id,
                                        FavoriteItemType.DICA,
                                        tip.title,
                                        tip.summary,
                                        tip.category.label,
                                        isFav
                                    )
                                },
                                testTag = "fav_tip_${tip.id}"
                            )
                        }
                    }

                    Text(text = tip.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${tip.readMinutes} min de leitura",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = tip.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (isLocked) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Checklist completa exclusiva Premium",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Button(
                                    onClick = onNavigatePremium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("unlock_tip_${tip.id}"),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("Desbloquear com Capilora Premium")
                                }
                            }
                        }
                    } else if (tip.actionChecklist.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                tip.actionChecklist.forEach { step ->
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(16.dp)
                                        )
                                        Text(text = step, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        TipEditorDialog(
            existing = editingTip,
            onDismiss = {
                showEditorDialog = false
                editingTip = null
            },
            onConfirm = { title, category, summary, readMinutes, premiumOnly, steps ->
                val current = editingTip
                if (current == null) {
                    onAddCustomTip(title, category, summary, readMinutes, premiumOnly, steps)
                } else {
                    onUpdateCustomTip(current.id, title, category, summary, readMinutes, premiumOnly, steps)
                }
                showEditorDialog = false
                editingTip = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TipEditorDialog(
    existing: CustomHairTip?,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        category: TipCategory,
        summary: String,
        readMinutes: Int,
        premiumOnly: Boolean,
        actionSteps: List<String>
    ) -> Unit
) {
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var category by remember(existing) {
        mutableStateOf(existing?.let { TipCategory.fromRaw(it.category) } ?: TipCategory.HIDRATACAO)
    }
    var summary by remember(existing) { mutableStateOf(existing?.summary.orEmpty()) }
    var readMinutes by remember(existing) { mutableIntStateOf((existing?.readMinutes ?: 2).coerceIn(1, 15)) }
    var premiumOnly by remember(existing) { mutableStateOf(existing?.premiumOnly ?: false) }
    var stepsRaw by remember(existing) {
        mutableStateOf(existing?.actionSteps?.joinToString("\n").orEmpty())
    }

    val canSubmit = title.trim().length >= 3 && summary.trim().length >= 5

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (existing == null) "Criar Nova Dica" else "Editar Dica")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text("Título da dica") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tip_editor_title_input")
                )

                Text(
                    text = "Categoria",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TipCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = summary,
                    onValueChange = { if (it.length <= 400) summary = it },
                    label = { Text("Resumo prático") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tip_editor_summary_input")
                )

                OutlinedTextField(
                    value = stepsRaw,
                    onValueChange = { stepsRaw = it },
                    label = { Text("Passos rápidos (1 por linha, máx. 8)") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tip_editor_steps_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tempo de leitura: $readMinutes min",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = false,
                            onClick = { if (readMinutes > 1) readMinutes-- },
                            label = { Text("-") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = { if (readMinutes < 15) readMinutes++ },
                            label = { Text("+") }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (premiumOnly) "Classificação: Premium" else "Classificação: Gratuita",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "Organiza as tuas dicas por nível de acesso.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = premiumOnly,
                        onCheckedChange = { premiumOnly = it },
                        modifier = Modifier.testTag("tip_editor_premium_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val steps = stepsRaw
                        .lines()
                        .map { it.trim().take(180) }
                        .filter { it.isNotEmpty() }
                        .take(8)
                    onConfirm(
                        title.trim(),
                        category,
                        summary.trim(),
                        readMinutes,
                        premiumOnly,
                        steps
                    )
                },
                enabled = canSubmit,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tip_editor_save_button")
            ) {
                Text(if (existing == null) "Guardar Dica" else "Atualizar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar")
            }
        }
    )
}
