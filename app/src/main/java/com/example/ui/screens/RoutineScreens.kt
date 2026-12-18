package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.FavoriteItem
import com.example.data.model.FavoriteItemType
import com.example.data.model.GrowthLog
import com.example.data.model.ProtocolStage
import com.example.data.model.ProtocolStep
import com.example.data.model.ScalpHealth
import com.example.navigation.CapiloraDestination
import com.example.ui.components.CapiloraEmptyCard
import com.example.ui.components.CapiloraErrorBanner
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SectionHeader
import com.example.viewmodel.DataUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProtocolScreen(
    protocolState: DataUiState<List<ProtocolStep>>,
    isGeneratingProtocol: Boolean,
    onGenerateWithAi: () -> Unit,
    onAddStep: (String, ProtocolStage, String, String, Int) -> Unit,
    onUpdateStep: (String, String, ProtocolStage, String, String, Int) -> Unit,
    onToggleStep: (String, Boolean) -> Unit,
    onDeleteStep: (String) -> Unit
) {
    val filters = listOf("Todas", "Diárias", "Semanais", "Mensais", "Desafios 7-30d")
    var selectedFilter by remember { mutableStateOf("Todas") }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingStep by remember { mutableStateOf<ProtocolStep?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Meu Protocolo",
                subtitle = "Rotinas diárias, semanais, mensais e desafios de 7, 15 e 30 dias"
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onGenerateWithAi,
                    enabled = !isGeneratingProtocol,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("protocol_generate_ai_button"),
                    shape = RoundedCornerShape(50)
                ) {
                    if (isGeneratingProtocol) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("A gerar...")
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gerar com IA")
                    }
                }

                OutlinedButton(
                    onClick = {
                        editingStep = null
                        showAddDialog = true
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("protocol_add_step_button"),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nova Atividade")
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    FilterChip(
                        selected = selectedFilter == f,
                        onClick = { selectedFilter = f },
                        label = { Text(f) }
                    )
                }
            }
        }

        when (protocolState) {
            DataUiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is DataUiState.Error -> {
                item { CapiloraErrorBanner(message = protocolState.message) }
            }
            is DataUiState.Success -> {
                val steps = protocolState.data.filter { step ->
                    when (selectedFilter) {
                        "Diárias" -> step.dayLabel.contains("Diár", ignoreCase = true)
                        "Semanais" -> step.dayLabel.contains("Sem", ignoreCase = true) || step.dayLabel.contains("Segu", ignoreCase = true)
                        "Mensais" -> step.dayLabel.contains("Mens", ignoreCase = true)
                        "Desafios 7-30d" -> step.dayLabel.contains("Desafio", ignoreCase = true) || step.dayLabel.contains("dia", ignoreCase = true)
                        else -> true
                    }
                }

                if (steps.isEmpty()) {
                    item {
                        CapiloraEmptyCard(
                            title = "Nenhuma atividade nesta categoria",
                            message = "Adiciona uma nova rotina ou gera um cronograma personalizado com a IA Capilora.",
                            actionLabel = "Gerar com IA",
                            onActionClick = onGenerateWithAi
                        )
                    }
                } else {
                    val done = steps.count { it.completed }
                    val fraction = if (steps.isNotEmpty()) done.toFloat() / steps.size else 0f
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Progresso do Protocolo", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "$done de ${steps.size} concluídas",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            }
                        }
                    }

                    items(steps, key = { it.id }) { step ->
                        val stage = ProtocolStage.fromRaw(step.stage)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("protocol_step_${step.id}"),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Checkbox(
                                    checked = step.completed,
                                    onCheckedChange = { checked -> onToggleStep(step.id, checked) },
                                    modifier = Modifier.testTag("protocol_check_${step.id}")
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CategoryBadge(label = step.dayLabel)
                                        CategoryBadge(
                                            label = "${stage.label} · ${step.durationMinutes} min",
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Text(
                                        text = step.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        textDecoration = if (step.completed) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    if (step.description.isNotBlank()) {
                                        Text(
                                            text = step.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingStep = step
                                            showAddDialog = true
                                        },
                                        modifier = Modifier.testTag("protocol_edit_${step.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "Editar etapa",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteStep(step.id) },
                                        modifier = Modifier.testTag("protocol_delete_${step.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Remover etapa",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        val current = editingStep
        var dayLabel by remember(current) { mutableStateOf(current?.dayLabel ?: "Esta Semana") }
        var stage by remember(current) {
            mutableStateOf(current?.let { ProtocolStage.fromRaw(it.stage) } ?: ProtocolStage.HIDRATACAO)
        }
        var title by remember(current) { mutableStateOf(current?.title.orEmpty()) }
        var description by remember(current) { mutableStateOf(current?.description.orEmpty()) }
        var durationText by remember(current) { mutableStateOf(current?.durationMinutes?.toString() ?: "25") }

        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                editingStep = null
            },
            title = { Text(if (current == null) "Nova Atividade do Protocolo" else "Editar Atividade") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = dayLabel,
                        onValueChange = { dayLabel = it.take(40) },
                        label = { Text("Frequência / Dia / Desafio") },
                        placeholder = { Text("Ex: Diária, Desafio 7 Dias, Segunda") },
                        singleLine = true
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ProtocolStage.entries.forEach { st ->
                            FilterChip(
                                selected = stage == st,
                                onClick = { stage = st },
                                label = { Text(st.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(100) },
                        label = { Text("Título da atividade") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it.take(500) },
                        label = { Text("Notas de aplicação") },
                        maxLines = 3
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Duração (minutos)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mins = durationText.toIntOrNull()?.coerceIn(1, 180) ?: 20
                        if (current == null) {
                            onAddStep(dayLabel, stage, title, description, mins)
                        } else {
                            onUpdateStep(current.id, dayLabel, stage, title, description, mins)
                        }
                        showAddDialog = false
                        editingStep = null
                    },
                    enabled = dayLabel.isNotBlank() && title.isNotBlank()
                ) {
                    Text(if (current == null) "Guardar" else "Atualizar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddDialog = false
                        editingStep = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    growthLogsState: DataUiState<List<GrowthLog>>,
    onAddLog: (Double, ScalpHealth, String, Uri?) -> Unit,
    onDeleteLog: (String) -> Unit
) {
    var showLogDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Progresso & Hábitos",
                subtitle = "Registo histórico de medições, saúde da raiz e fotografias de evolução",
                actionLabel = "Registar",
                onActionClick = { showLogDialog = true }
            )
        }

        when (growthLogsState) {
            DataUiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is DataUiState.Error -> {
                item { CapiloraErrorBanner(message = growthLogsState.message) }
            }
            is DataUiState.Success -> {
                val logs = growthLogsState.data
                if (logs.isEmpty()) {
                    item {
                        CapiloraEmptyCard(
                            title = "Ainda sem registos de progresso",
                            message = "Regista o comprimento atual em centímetros e adiciona uma fotografia opcional de evolução para acompanhar o teu percurso.",
                            actionLabel = "Fazer Primeiro Registo",
                            onActionClick = { showLogDialog = true }
                        )
                    }
                } else {
                    val firstCm = logs.first().lengthCm
                    val latest = logs.last()
                    val delta = latest.lengthCm - firstCm

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatMetricCard(
                                label = "Comprimento Atual",
                                value = "${String.format("%.1f", latest.lengthCm)} cm",
                                modifier = Modifier.weight(1f)
                            )
                            StatMetricCard(
                                label = "Evolução Histórica",
                                value = "${if (delta >= 0) "+" else ""}${String.format("%.1f", delta)} cm",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        GrowthChartCard(logs = logs)
                    }

                    items(logs.reversed(), key = { it.id }) { entry ->
                        val scalp = ScalpHealth.fromRaw(entry.scalpHealth)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${String.format("%.1f", entry.lengthCm)} cm",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            CategoryBadge(label = "Raiz: ${scalp.label}")
                                        }
                                        Text(
                                            text = entry.recordedDateLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (entry.notes.isNotBlank()) {
                                            Text(text = entry.notes, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    IconButton(
                                        onClick = { onDeleteLog(entry.id) },
                                        modifier = Modifier.testTag("delete_growth_${entry.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Remover registo",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (entry.photoUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = entry.photoUrl,
                                        contentDescription = "Fotografia de evolução",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogDialog) {
        var cmText by remember { mutableStateOf("") }
        var scalpHealth by remember { mutableStateOf(ScalpHealth.OTIMO) }
        var notes by remember { mutableStateOf("") }
        var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }

        val photoPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                selectedPhotoUri = uri
            }
        }

        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = { Text("Registar Progresso & Evolução") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = cmText,
                        onValueChange = { cmText = it.replace(',', '.').take(6) },
                        label = { Text("Comprimento atual (cm)") },
                        placeholder = { Text("Ex: 32.5") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("growth_length_input")
                    )
                    Text("Saúde do couro cabeludo", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ScalpHealth.entries.forEach { state ->
                            FilterChip(
                                selected = scalpHealth == state,
                                onClick = { scalpHealth = state },
                                label = { Text(state.label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it.take(400) },
                        label = { Text("Hábitos e observações") },
                        placeholder = { Text("Hidratação mantida, touca de cetim usada...") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (selectedPhotoUri == null) "Adicionar Foto de Evolução" else "Foto Selecionada ✓")
                    }

                    if (selectedPhotoUri != null) {
                        AsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Pré-visualização",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                }
            },
            confirmButton = {
                val parsed = cmText.toDoubleOrNull()
                Button(
                    onClick = {
                        if (parsed != null && parsed in 1.0..200.0) {
                            onAddLog(parsed, scalpHealth, notes, selectedPhotoUri)
                            showLogDialog = false
                        }
                    },
                    enabled = parsed != null && parsed in 1.0..200.0,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("growth_save_button")
                ) {
                    Text("Guardar Registo")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun StatMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun GrowthChartCard(logs: List<GrowthLog>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Curva de Crescimento Capilar", style = MaterialTheme.typography.titleMedium)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                val padX = 24f
                val padY = 20f
                val chartW = (size.width - padX * 2).coerceAtLeast(1f)
                val chartH = (size.height - padY * 2).coerceAtLeast(1f)

                for (i in 0..2) {
                    val y = padY + (chartH / 2f) * i
                    drawLine(
                        color = gridColor,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 2f
                    )
                }

                val minVal = logs.minOf { it.lengthCm } - 1.0
                val maxVal = logs.maxOf { it.lengthCm } + 1.0
                val range = (maxVal - minVal).coerceAtLeast(1.0)

                val points = logs.mapIndexed { idx, log ->
                    val x = if (logs.size == 1) {
                        padX + chartW / 2f
                    } else {
                        padX + (chartW * idx / (logs.size - 1))
                    }
                    val normY = ((log.lengthCm - minVal) / range).toFloat()
                    val y = padY + chartH * (1f - normY)
                    Offset(x, y)
                }

                if (points.size > 1) {
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { pt -> lineTo(pt.x, pt.y) }
                    }
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 6f, cap = StrokeCap.Round)
                    )
                }

                points.forEach { pt ->
                    drawCircle(color = pointColor, radius = 9f, center = pt)
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    favoritesState: DataUiState<List<FavoriteItem>>,
    onRemoveFavorite: (FavoriteItem) -> Unit,
    onNavigate: (CapiloraDestination) -> Unit
) {
    val filters = listOf<FavoriteItemType?>(null) + FavoriteItemType.entries
    var selectedType by remember { mutableStateOf<FavoriteItemType?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Biblioteca de Favoritos",
                subtitle = "Receitas, vídeos, dicas, áudios, e-books, cursos, aulas e protocolos"
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = { Text(type?.label ?: "Todos") }
                    )
                }
            }
        }

        when (favoritesState) {
            DataUiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is DataUiState.Error -> {
                item { CapiloraErrorBanner(message = favoritesState.message) }
            }
            is DataUiState.Success -> {
                val filtered = favoritesState.data.filter { fav ->
                    selectedType == null || fav.itemType == selectedType!!.name
                }
                if (filtered.isEmpty()) {
                    item {
                        CapiloraEmptyCard(
                            title = "Ainda sem favoritos guardados",
                            message = "Toca no ícone de marcador em qualquer receita, vídeo, dica, áudio, e-book ou curso para guardar na tua biblioteca pessoal.",
                            actionLabel = "Explorar Receitas",
                            onActionClick = { onNavigate(CapiloraDestination.RECIPES) }
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { fav ->
                        val type = FavoriteItemType.fromRaw(fav.itemType)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CategoryBadge(label = type.label)
                                        CategoryBadge(
                                            label = fav.category,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Text(text = fav.title, style = MaterialTheme.typography.titleMedium)
                                    if (fav.subtitle.isNotBlank()) {
                                        Text(
                                            text = fav.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onRemoveFavorite(fav) },
                                    modifier = Modifier.testTag("remove_fav_${fav.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Remover favorito",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
