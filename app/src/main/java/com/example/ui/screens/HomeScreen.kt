package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CapiloraCatalog
import com.example.data.model.GrowthLog
import com.example.data.model.HairGoal
import com.example.data.model.HairLength
import com.example.data.model.HairType
import com.example.data.model.ProtocolStep
import com.example.data.model.UserProfile
import com.example.navigation.CapiloraDestination
import com.example.ui.components.CapiloraMascotImage
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SectionHeader
import java.util.Calendar

private data class QuickModuleTile(
    val destination: CapiloraDestination,
    val subtitle: String,
    val icon: ImageVector
)

private data class PersonalizedRec(
    val tag: String,
    val title: String,
    val reason: String,
    val destination: CapiloraDestination
)

@Composable
fun HomeScreen(
    userProfile: UserProfile?,
    protocolSteps: List<ProtocolStep>,
    growthLogs: List<GrowthLog>,
    favoritesCount: Int,
    compactCards: Boolean,
    onNavigate: (CapiloraDestination) -> Unit,
    onOpenAiAdvisor: () -> Unit
) {
    val firstName = (userProfile?.displayName ?: "Membro").substringBefore(" ")
    val hairType = HairType.fromRaw(userProfile?.hairType.orEmpty())
    val hairLength = HairLength.fromRaw(userProfile?.hairLength.orEmpty())
    val hairGoal = HairGoal.fromRaw(userProfile?.hairGoal.orEmpty())

    val greetingPrefix = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Bom dia"
            in 12..18 -> "Boa tarde"
            else -> "Boa noite"
        }
    }

    val dayIndex = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val dailyQuote = CapiloraCatalog.dailyMotivationalQuotes[dayIndex % CapiloraCatalog.dailyMotivationalQuotes.size]
    val recipeOfDay = CapiloraCatalog.recipes[dayIndex % CapiloraCatalog.recipes.size]
    val tipOfDay = CapiloraCatalog.tips[dayIndex % CapiloraCatalog.tips.size]

    val completedSteps = protocolSteps.count { it.completed }
    val protocolProgress = if (protocolSteps.isEmpty()) 0f else completedSteps.toFloat() / protocolSteps.size
    val latestLength = growthLogs.lastOrNull()?.lengthCm

    val recommendations = remember(userProfile) {
        buildList {
            if (hairGoal == HairGoal.CRESCIMENTO || "Crescimento lento" in userProfile?.difficulties.orEmpty()) {
                add(
                    PersonalizedRec(
                        tag = "Para Crescimento",
                        title = "Tónico Raiz de Gengibre & Alecrim",
                        reason = "Alinhado ao teu objetivo: ${hairGoal.label}",
                        destination = CapiloraDestination.RECIPES
                    )
                )
            }
            if (hairType == HairType.TRANCAS || "Usa tranças protetoras" in userProfile?.habits.orEmpty()) {
                add(
                    PersonalizedRec(
                        tag = "Vídeo Recomendado",
                        title = "Rotina Completa para Tranças sem Tração",
                        reason = "Selecionado pelos teus hábitos de proteção",
                        destination = CapiloraDestination.VIDEOS
                    )
                )
            }
            if ("Ressecamento" in userProfile?.difficulties.orEmpty() || hairGoal == HairGoal.HIDRATACAO) {
                add(
                    PersonalizedRec(
                        tag = "Hidratação Profunda",
                        title = "Máscara Nutritiva de Abacate & Karité",
                        reason = "Ajuda a suavizar fios secos e selar pontas",
                        destination = CapiloraDestination.RECIPES
                    )
                )
            }
            add(
                PersonalizedRec(
                    tag = "Dica Personalizada",
                    title = "Proteção Noturna em Cetim ou Seda",
                    reason = "Ideal para ${hairType.label} · ${hairLength.label}",
                    destination = CapiloraDestination.TIPS
                )
            )
            add(
                PersonalizedRec(
                    tag = "Protocolo IA",
                    title = "Gerar Cronograma Natural para Ti",
                    reason = "Personalizado com base nas respostas do teu perfil",
                    destination = CapiloraDestination.PROTOCOL
                )
            )
        }.take(4)
    }

    val quickModules = listOf(
        QuickModuleTile(CapiloraDestination.RECIPES, "Fórmulas naturais", Icons.Filled.Spa),
        QuickModuleTile(CapiloraDestination.VIDEOS, "Feed vertical", Icons.Filled.PlayCircle),
        QuickModuleTile(CapiloraDestination.TIPS, "7 categorias", Icons.Filled.Lightbulb),
        QuickModuleTile(CapiloraDestination.PROTOCOL, "Rotina semanal", Icons.Filled.CalendarMonth),
        QuickModuleTile(CapiloraDestination.PROGRESS, "Crescimento cm", Icons.Filled.TrendingUp),
        QuickModuleTile(CapiloraDestination.FAVORITES, "$favoritesCount guardados", Icons.Filled.Bookmark),
        QuickModuleTile(CapiloraDestination.COURSES, "Academia Afro", Icons.Filled.School),
        QuickModuleTile(CapiloraDestination.STORE, "Botânica & Óleos", Icons.Filled.ShoppingBag),
        QuickModuleTile(CapiloraDestination.PREMIUM, "Plano VIP", Icons.Filled.AutoAwesome),
        QuickModuleTile(CapiloraDestination.SETTINGS, "Preferências", Icons.Filled.Settings)
    )

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Saudação Personalizada + Mascote Oficial Transparente
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceContainerLow,
                                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CategoryBadge(
                            label = "A beleza começa na raiz",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "$greetingPrefix, $firstName",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${hairType.label} · ${hairGoal.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onOpenAiAdvisor,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_open_ai_button"),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Consultora IA", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    CapiloraMascotImage(size = 112.dp)
                }
            }
        }

        // 2. Frase Motivacional Diária
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.FormatQuote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "INSPIRAÇÃO DO DIA",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "\"$dailyQuote\"",
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Convite ao Questionário caso ainda não concluído
        if (userProfile?.onboardingCompleted != true) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(CapiloraDestination.PROFILE) }
                        .testTag("home_complete_questionnaire_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Completa o teu Questionário Capilar",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Personaliza receitas, dicas e protocolo segundo os teus hábitos e objetivos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Abrir Perfil",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // 3. Barra de Progresso (Protocolo + Crescimento)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(CapiloraDestination.PROTOCOL) }
                        .testTag("home_protocol_summary_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Meu Protocolo",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (protocolSteps.isEmpty()) "Iniciar" else "$completedSteps/${protocolSteps.size} feitas",
                            style = MaterialTheme.typography.titleLarge
                        )
                        LinearProgressIndicator(
                            progress = { protocolProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(CapiloraDestination.PROGRESS) }
                        .testTag("home_progress_summary_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Crescimento",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (latestLength != null) "${String.format("%.1f", latestLength)} cm" else "Registar",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${growthLogs.size} medições guardadas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 4. Receita do Dia
        if (!compactCards) {
            item {
                SectionHeader(
                    title = "Receita do Dia",
                    actionLabel = "Ver Todas",
                    onActionClick = { onNavigate(CapiloraDestination.RECIPES) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(CapiloraDestination.RECIPES) }
                        .testTag("home_hero_recipes_card"),
                    shape = MaterialTheme.shapes.large,
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = recipeOfDay.imageRes),
                            contentDescription = recipeOfDay.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(176.dp)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xD924160F))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${recipeOfDay.category.uppercase()} · ${recipeOfDay.durationLabel} · ${if (recipeOfDay.premiumOnly) "PREMIUM" else "GRATUITA"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF7EBD2)
                            )
                            Text(
                                text = recipeOfDay.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = recipeOfDay.benefit,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFF3E7DD),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 5. Recomendações Personalizadas
        item {
            SectionHeader(
                title = "Recomendado Para Ti",
                subtitle = "Com base no teu perfil: ${hairType.label}"
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(recommendations) { rec ->
                    Card(
                        modifier = Modifier
                            .width(232.dp)
                            .clickable { onNavigate(rec.destination) },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CategoryBadge(
                                label = rec.tag,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = rec.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = rec.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 6. Dica Diária
        item {
            SectionHeader(
                title = "Dica Diária",
                actionLabel = "Ver Dicas",
                onActionClick = { onNavigate(CapiloraDestination.TIPS) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(CapiloraDestination.TIPS) },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CategoryBadge(label = tipOfDay.category.label)
                        Text(text = tipOfDay.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = tipOfDay.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Abrir Dicas",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 7. Acessos Rápidos
        item {
            SectionHeader(
                title = "Acessos Rápidos",
                subtitle = "Todos os módulos Capilora ao alcance de um toque"
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(quickModules) { tile ->
                    Surface(
                        onClick = { onNavigate(tile.destination) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .width(126.dp)
                            .testTag("home_tile_${tile.destination.route}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = tile.icon,
                                    contentDescription = tile.destination.title,
                                    modifier = Modifier
                                        .padding(9.dp)
                                        .size(20.dp)
                                )
                            }
                            Text(
                                text = tile.destination.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = tile.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
