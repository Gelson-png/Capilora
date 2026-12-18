package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CapiloraCatalog
import com.example.data.model.FavoriteItemType
import com.example.data.model.ManualPaymentMethod
import com.example.data.model.ManualPaymentRequest
import com.example.ui.components.CategoryBadge
import com.example.ui.components.FavoriteIconButton
import com.example.ui.components.ManualPaymentBottomSheet
import com.example.ui.components.SectionHeader

private data class PendingPaymentDraft(
    val title: String,
    val category: String,
    val amount: String
)

@Composable
fun PremiumScreen(
    planTier: String,
    paymentRequests: List<ManualPaymentRequest>,
    onSubmitPaymentRequest: (String, String, String, ManualPaymentMethod, String) -> Unit
) {
    var paymentDraft by remember { mutableStateOf<PendingPaymentDraft?>(null) }
    val benefits = listOf(
        "Acesso ilimitado a todos os vídeos e masterclasses exclusivas",
        "Protocolos personalizados ilimitados gerados com IA Capilora",
        "15% de desconto permanente na Loja Botânica Capilora",
        "Acompanhamento avançado de retenção de comprimento e porosidade",
        "Suporte prioritário com validação rápida de pagamentos manuais"
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.tertiaryContainer,
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "PLANO ATUAL: $planTier",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Capilora Premium",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Eleva o teu ritual capilar com conteúdos exclusivos, cursos curados e planos sob medida.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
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
                    Text("O que inclui", style = MaterialTheme.typography.titleMedium)
                    benefits.forEach { item ->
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
                                    .size(18.dp)
                            )
                            Text(text = item, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlanOptionCard(
                    title = "Mensal",
                    price = "9,90 €",
                    badge = "Flexível",
                    onSelect = {
                        paymentDraft = PendingPaymentDraft(
                            title = "Capilora Premium Mensal",
                            category = "PREMIUM",
                            amount = "9,90 €"
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("premium_monthly_button")
                )
                PlanOptionCard(
                    title = "Anual VIP",
                    price = "89,00 €",
                    badge = "Poupa 25%",
                    highlighted = true,
                    onSelect = {
                        paymentDraft = PendingPaymentDraft(
                            title = "Capilora Premium Anual VIP",
                            category = "PREMIUM",
                            amount = "89,00 €"
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("premium_annual_button")
                )
            }
        }

        val premiumRequests = paymentRequests.filter { it.itemCategory == "PREMIUM" }
        if (premiumRequests.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Os Teus Pedidos Premium",
                    subtitle = "Estado atualizado pela administração"
                )
            }
            items(premiumRequests, key = { it.id }) { req ->
                PaymentRequestStatusCard(request = req)
            }
        }
    }

    paymentDraft?.let { draft ->
        ManualPaymentBottomSheet(
            itemTitle = draft.title,
            itemCategory = draft.category,
            amountLabel = draft.amount,
            onSubmit = { method, ref ->
                onSubmitPaymentRequest(draft.title, draft.category, draft.amount, method, ref)
            },
            onDismiss = { paymentDraft = null }
        )
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    badge: String,
    highlighted: Boolean = false,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryBadge(
                label = badge,
                containerColor = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = price,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("Ativar", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreScreen(
    favoriteIds: Set<String>,
    paymentRequests: List<ManualPaymentRequest>,
    onToggleFavorite: (String, FavoriteItemType, String, String, String, Boolean) -> Unit,
    onSubmitPaymentRequest: (String, String, String, ManualPaymentMethod, String) -> Unit
) {
    val categories = listOf("Todos", "Óleos & Séruns", "Nutrição", "Acessórios", "Kits")
    var selectedCategory by remember { mutableStateOf("Todos") }
    var paymentDraft by remember { mutableStateOf<PendingPaymentDraft?>(null) }

    val products = remember(selectedCategory) {
        CapiloraCatalog.products.filter { selectedCategory == "Todos" || it.category == selectedCategory }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Loja Capilora",
                subtitle = "Elixires botânicos, manteigas puras e acessórios em cetim"
            )
        }

        item {
            Image(
                painter = painterResource(id = R.drawable.img_store_boutique_1797464241445),
                contentDescription = "Coleção boutique Capilora",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(MaterialTheme.shapes.large)
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        items(products, key = { it.id }) { product ->
            val isFav = favoriteIds.contains(product.id)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("store_product_${product.id}"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = product.imageRes),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                    )
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryBadge(label = "${product.category} · ${product.volumeLabel}")
                            FavoriteIconButton(
                                isFavorite = isFav,
                                onToggle = {
                                    onToggleFavorite(
                                        product.id,
                                        FavoriteItemType.PRODUTO,
                                        product.name,
                                        "${product.priceLabel} — ${product.summary}",
                                        product.category,
                                        isFav
                                    )
                                },
                                testTag = "fav_product_${product.id}"
                            )
                        }
                        Text(text = product.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = product.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            product.keyBotanicals.forEach { tag ->
                                CategoryBadge(
                                    label = tag,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = product.priceLabel,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = {
                                    paymentDraft = PendingPaymentDraft(
                                        title = product.name,
                                        category = "LOJA",
                                        amount = product.priceLabel
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("buy_product_${product.id}"),
                                shape = RoundedCornerShape(50)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingBag,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Encomendar")
                            }
                        }
                    }
                }
            }
        }

        val storeRequests = paymentRequests.filter { it.itemCategory == "LOJA" }
        if (storeRequests.isNotEmpty()) {
            item { SectionHeader(title = "Encomendas Recentes") }
            items(storeRequests, key = { it.id }) { req ->
                PaymentRequestStatusCard(request = req)
            }
        }
    }

    paymentDraft?.let { draft ->
        ManualPaymentBottomSheet(
            itemTitle = draft.title,
            itemCategory = draft.category,
            amountLabel = draft.amount,
            onSubmit = { method, ref ->
                onSubmitPaymentRequest(draft.title, draft.category, draft.amount, method, ref)
            },
            onDismiss = { paymentDraft = null }
        )
    }
}

@Composable
fun CoursesScreen(
    favoriteIds: Set<String>,
    paymentRequests: List<ManualPaymentRequest>,
    onToggleFavorite: (String, FavoriteItemType, String, String, String, Boolean) -> Unit,
    onSubmitPaymentRequest: (String, String, String, ManualPaymentMethod, String) -> Unit
) {
    var paymentDraft by remember { mutableStateOf<PendingPaymentDraft?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Cursos & Academia",
                subtitle = "Formações estruturadas sobre saúde folicular e fitoterapia capilar"
            )
        }

        items(CapiloraCatalog.courses, key = { it.id }) { course ->
            val isFav = favoriteIds.contains(course.id)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("course_card_${course.id}"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    Image(
                        painter = painterResource(id = course.imageRes),
                        contentDescription = course.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                    )
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryBadge(label = "${course.level} · ${course.lessonsCount} aulas (${course.durationLabel})")
                            FavoriteIconButton(
                                isFavorite = isFav,
                                onToggle = {
                                    onToggleFavorite(
                                        course.id,
                                        FavoriteItemType.CURSO,
                                        course.title,
                                        "${course.priceLabel} — ${course.summary}",
                                        course.level,
                                        isFav
                                    )
                                },
                                testTag = "fav_course_${course.id}"
                            )
                        }
                        Text(text = course.title, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = course.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                course.modules.forEach { module ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(text = module, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = course.priceLabel,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = {
                                    paymentDraft = PendingPaymentDraft(
                                        title = course.title,
                                        category = "CURSO",
                                        amount = course.priceLabel
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("enroll_course_${course.id}"),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text("Inscrever-me")
                            }
                        }
                    }
                }
            }
        }

        val courseRequests = paymentRequests.filter { it.itemCategory == "CURSO" }
        if (courseRequests.isNotEmpty()) {
            item { SectionHeader(title = "As Tuas Inscrições") }
            items(courseRequests, key = { it.id }) { req ->
                PaymentRequestStatusCard(request = req)
            }
        }
    }

    paymentDraft?.let { draft ->
        ManualPaymentBottomSheet(
            itemTitle = draft.title,
            itemCategory = draft.category,
            amountLabel = draft.amount,
            onSubmit = { method, ref ->
                onSubmitPaymentRequest(draft.title, draft.category, draft.amount, method, ref)
            },
            onDismiss = { paymentDraft = null }
        )
    }
}

@Composable
fun PaymentRequestStatusCard(request: ManualPaymentRequest) {
    val method = ManualPaymentMethod.fromRaw(request.paymentMethod)
    val badgeColor = when (request.status) {
        "APROVADO" -> MaterialTheme.colorScheme.secondaryContainer
        "REJEITADO" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = request.itemTitle, style = MaterialTheme.typography.titleSmall)
                CategoryBadge(
                    label = request.status,
                    containerColor = badgeColor,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "${request.amountLabel} · ${method.label} · Ref: ${request.referenceCode}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
