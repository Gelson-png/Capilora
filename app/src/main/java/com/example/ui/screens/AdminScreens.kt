package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AdminContentItem
import com.example.data.model.AdminContentType
import com.example.data.model.AdminUserRecord
import com.example.data.model.ManualPaymentRequest
import com.example.ui.components.CapiloraEmptyCard
import com.example.ui.components.CapiloraErrorBanner
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SectionHeader
import com.example.viewmodel.DataUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    userEmail: String?,
    adminContentState: DataUiState<List<AdminContentItem>>,
    adminUsersState: DataUiState<List<AdminUserRecord>>,
    paymentRequestsState: DataUiState<List<ManualPaymentRequest>>,
    onSaveContent: (
        String?,
        String,
        AdminContentType,
        String,
        String,
        String,
        Uri?,
        Uri?,
        String,
        String,
        Boolean,
        Boolean
    ) -> Unit,
    onDeleteContent: (String) -> Unit,
    onSuspendUser: (String, Boolean) -> Unit,
    onApprovePayment: (String, String, String) -> Unit
) {
    val isOwnerOrAdmin = userEmail.equals("mcwhip085@gmail.com", ignoreCase = true) ||
        userEmail.equals("gelsonchicotestudio@gmail.com", ignoreCase = true) ||
        userEmail?.contains("admin", ignoreCase = true) == true

    var selectedTab by remember { mutableIntStateOf(0) }
    var showContentEditor by remember { mutableStateOf(false) }
    var editingContent by remember { mutableStateOf<AdminContentItem?>(null) }

    if (!isOwnerOrAdmin) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Acesso Restrito ao Painel Administrativo",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Esta área é exclusiva para administradores autorizados e para o proprietário do Capilora.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
        return
    }

    val contentList = (adminContentState as? DataUiState.Success)?.data.orEmpty()
    val userList = (adminUsersState as? DataUiState.Success)?.data.orEmpty()
    val paymentRequestList = (paymentRequestsState as? DataUiState.Success)?.data.orEmpty()
    val pendingPayments = paymentRequestList.filter { it.status == "PENDENTE" }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionHeader(
                        title = "Painel Administrativo",
                        subtitle = "Gestão avançada de conteúdos, clientes e pagamentos manuais"
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (userEmail.equals("mcwhip085@gmail.com", ignoreCase = true) || userEmail.equals("gelsonchicotestudio@gmail.com", ignoreCase = true)) "Proprietário" else "Administrador",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Metrics Overview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    title = "Clientes",
                    value = "${userList.size}",
                    icon = Icons.Filled.People,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = "Conteúdos",
                    value = "${contentList.size}",
                    icon = Icons.Filled.Spa,
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    title = "Pendentes",
                    value = "${pendingPayments.size}",
                    icon = Icons.Filled.ReceiptLong,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 0.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Gestão CMS (${contentList.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Pagamentos (${pendingPayments.size})") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Clientes (${userList.size})") }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                // CMS Content Manager Tab
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Conteúdos Publicados", style = MaterialTheme.typography.titleMedium)
                        Button(
                            onClick = {
                                editingContent = null
                                showContentEditor = true
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("admin_add_content_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Novo Conteúdo")
                        }
                    }
                }

                if (contentList.isEmpty()) {
                    item {
                        CapiloraEmptyCard(
                            title = "Nenhum conteúdo publicado",
                            message = "Cria receitas, vídeos, dicas, e-books ou cursos diretamente a partir do painel para publicação instantânea na app."
                        )
                    }
                } else {
                    items(contentList, key = { it.id }) { item ->
                        val type = AdminContentType.fromRaw(item.contentType)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CategoryBadge(label = type.label)
                                        CategoryBadge(
                                            label = if (item.published) "Publicado" else "Oculto",
                                            containerColor = if (item.published) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            contentColor = if (item.published) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = {
                                                editingContent = item
                                                showContentEditor = true
                                            }
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(
                                            onClick = { onDeleteContent(item.id) }
                                        ) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = item.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            1 -> {
                // Payment Approvals Tab
                item {
                    Text("Pedidos de Pagamento Manuais", style = MaterialTheme.typography.titleMedium)
                }
                if (paymentRequestList.isEmpty()) {
                    item {
                        CapiloraEmptyCard(
                            title = "Sem pedidos de pagamento",
                            message = "Nenhum cliente submeteu comprovativos de transferência ou Multicaixa até ao momento."
                        )
                    }
                } else {
                    items(paymentRequestList, key = { it.id }) { req ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = req.itemTitle, style = MaterialTheme.typography.titleSmall)
                                    CategoryBadge(
                                        label = req.status,
                                        containerColor = when (req.status) {
                                            "APROVADO" -> MaterialTheme.colorScheme.secondaryContainer
                                            "REJEITADO" -> MaterialTheme.colorScheme.errorContainer
                                            else -> MaterialTheme.colorScheme.tertiaryContainer
                                        }
                                    )
                                }
                                Text(
                                    text = "${req.amountLabel} · Ref: ${req.referenceCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (req.status == "PENDENTE") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = { onApprovePayment(req.id, req.userId, "APROVADO") },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text("Aprovar (Ativar Premium)")
                                        }
                                        OutlinedButton(
                                            onClick = { onApprovePayment(req.id, req.userId, "REJEITADO") },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text("Rejeitar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // User Management Tab
                item {
                    Text("Gestão de Clientes", style = MaterialTheme.typography.titleMedium)
                }
                if (userList.isEmpty()) {
                    item {
                        CapiloraEmptyCard(
                            title = "Nenhum cliente registado",
                            message = "Os clientes que criarem conta aparecerão listados aqui."
                        )
                    }
                } else {
                    items(userList, key = { it.id }) { user ->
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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(text = user.displayName.ifBlank { "Membro Capilora" }, style = MaterialTheme.typography.titleSmall)
                                    Text(text = user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        CategoryBadge(label = user.planTier)
                                        if (user.suspended) {
                                            CategoryBadge(
                                                label = "Suspenso",
                                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onSuspendUser(user.id, !user.suspended) },
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(if (user.suspended) "Reativar" else "Suspender")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showContentEditor) {
        ContentEditorDialog(
            existing = editingContent,
            onDismiss = {
                showContentEditor = false
                editingContent = null
            },
            onSave = { id, title, type, cat, sum, details, mediaUri, coverUri, existingMedia, existingCover, premium, pub ->
                onSaveContent(id, title, type, cat, sum, details, mediaUri, coverUri, existingMedia, existingCover, premium, pub)
                showContentEditor = false
                editingContent = null
            }
        )
    }
}

@Composable
private fun AdminMetricCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContentEditorDialog(
    existing: AdminContentItem?,
    onDismiss: () -> Unit,
    onSave: (
        String?,
        String,
        AdminContentType,
        String,
        String,
        String,
        Uri?,
        Uri?,
        String,
        String,
        Boolean,
        Boolean
    ) -> Unit
) {
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var contentType by remember(existing) {
        mutableStateOf(existing?.let { AdminContentType.fromRaw(it.contentType) } ?: AdminContentType.RECEITA)
    }
    var category by remember(existing) { mutableStateOf(existing?.category.orEmpty().ifBlank { "Hidratação" }) }
    var summary by remember(existing) { mutableStateOf(existing?.summary.orEmpty()) }
    var details by remember(existing) { mutableStateOf(existing?.details.orEmpty()) }
    var premiumOnly by remember(existing) { mutableStateOf(existing?.premiumOnly ?: false) }
    var published by remember(existing) { mutableStateOf(existing?.published ?: true) }

    var selectedMediaUri by remember { mutableStateOf<Uri?>(null) }
    var selectedCoverUri by remember { mutableStateOf<Uri?>(null) }

    val mediaPicker = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) selectedMediaUri = uri
    }
    val coverPicker = rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) selectedCoverUri = uri
    }

    val canSave = title.trim().length >= 3 && summary.trim().length >= 5

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Novo Conteúdo CMS" else "Editar Conteúdo CMS") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("Título do Conteúdo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Tipo de Conteúdo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AdminContentType.entries.forEach { t ->
                        FilterChip(
                            selected = contentType == t,
                            onClick = { contentType = t },
                            label = { Text(t.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it.take(50) },
                    label = { Text("Categoria") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it.take(400) },
                    label = { Text("Resumo / Benefício Principal") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it.take(2000) },
                    label = { Text("Detalhes, Ingredientes ou Instruções") },
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(if (selectedMediaUri == null) "Carregar Média (Vídeo/Imagem)" else "Média Selecionada ✓")
                }

                OutlinedButton(
                    onClick = { coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(if (selectedCoverUri == null) "Carregar Capa / Imagem" else "Capa Selecionada ✓")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Exclusivo Premium", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = premiumOnly, onCheckedChange = { premiumOnly = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Publicado na App", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = published, onCheckedChange = { published = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        existing?.id,
                        title,
                        contentType,
                        category,
                        summary,
                        details,
                        selectedMediaUri,
                        selectedCoverUri,
                        existing?.mediaUrl.orEmpty(),
                        existing?.coverUrl.orEmpty(),
                        premiumOnly,
                        published
                    )
                },
                enabled = canSave,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (existing == null) "Publicar" else "Atualizar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
