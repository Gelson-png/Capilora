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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.ViewCompact
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppPreferences
import com.example.data.model.HairGoal
import com.example.data.model.HairLength
import com.example.data.model.HairPorosity
import com.example.data.model.HairQuestionnaireOptions
import com.example.data.model.HairType
import com.example.data.model.UserProfile
import com.example.navigation.CapiloraDestination
import com.example.ui.components.CapiloraMascotImage
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SectionHeader

private fun toggleMultiSelection(current: List<String>, option: String, maxItems: Int = 8): List<String> {
    return if (option in current) {
        current - option
    } else if (current.size < maxItems) {
        current + option
    } else {
        current
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    userEmail: String?,
    userProfile: UserProfile?,
    protocolCount: Int,
    growthCount: Int,
    favoritesCount: Int,
    onSaveProfile: (
        displayName: String,
        hairType: HairType,
        hairLength: HairLength,
        hairGoal: HairGoal,
        porosity: HairPorosity,
        characteristics: List<String>,
        difficulties: List<String>,
        habits: List<String>,
        preferences: List<String>
    ) -> Unit,
    onNavigate: (CapiloraDestination) -> Unit,
    onSignOut: () -> Unit
) {
    var displayName by remember(userProfile?.displayName) {
        mutableStateOf(userProfile?.displayName ?: "Membro Capilora")
    }
    var selectedHairType by remember(userProfile?.hairType) {
        mutableStateOf(HairType.fromRaw(userProfile?.hairType.orEmpty()))
    }
    var selectedHairLength by remember(userProfile?.hairLength) {
        mutableStateOf(HairLength.fromRaw(userProfile?.hairLength.orEmpty()))
    }
    var selectedGoal by remember(userProfile?.hairGoal) {
        mutableStateOf(HairGoal.fromRaw(userProfile?.hairGoal.orEmpty()))
    }
    var selectedPorosity by remember(userProfile?.porosity) {
        mutableStateOf(HairPorosity.fromRaw(userProfile?.porosity.orEmpty()))
    }
    var characteristics by remember(userProfile?.characteristics) {
        mutableStateOf(userProfile?.characteristics.orEmpty())
    }
    var difficulties by remember(userProfile?.difficulties) {
        mutableStateOf(userProfile?.difficulties.orEmpty())
    }
    var habits by remember(userProfile?.habits) {
        mutableStateOf(userProfile?.habits.orEmpty())
    }
    var preferences by remember(userProfile?.preferences) {
        mutableStateOf(userProfile?.preferences.orEmpty())
    }

    val completedDimensions = listOf(
        displayName.isNotBlank(),
        true, // hairType
        true, // hairLength
        characteristics.isNotEmpty(),
        difficulties.isNotEmpty(),
        habits.isNotEmpty(),
        preferences.isNotEmpty()
    ).count { it }
    val completionFraction = completedDimensions / 7f

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CapiloraMascotImage(size = 86.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = userProfile?.displayName ?: "Membro Capilora",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        if (!userEmail.isNullOrBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CategoryBadge(
                                label = "Plano ${userProfile?.planTier ?: "FREE"}",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            if (userProfile?.onboardingCompleted == true) {
                                CategoryBadge(label = "Perfil Personalizado")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatPill("Protocolo", "$protocolCount", Modifier.weight(1f)) {
                    onNavigate(CapiloraDestination.PROTOCOL)
                }
                ProfileStatPill("Registos", "$growthCount", Modifier.weight(1f)) {
                    onNavigate(CapiloraDestination.PROGRESS)
                }
                ProfileStatPill("Favoritos", "$favoritesCount", Modifier.weight(1f)) {
                    onNavigate(CapiloraDestination.FAVORITES)
                }
            }
        }

        // Questionário completo de Perfil & Personalização (Secção 3)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SectionHeader(
                        title = "Questionário de Personalização",
                        subtitle = "Guardado individualmente na tua conta para recomendações e IA"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Preenchimento do perfil",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${(completionFraction * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { completionFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    }

                    // Aviso educativo (sem diagnósticos médicos)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Text(
                                text = "Este questionário tem caráter exclusivamente cosmético e educativo para personalizar a tua rotina. Não substitui avaliação dermatológica nem constitui diagnóstico médico.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(80) },
                        label = { Text("Nome no perfil") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    Text("1. Tipo de cabelo", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HairType.entries.forEach { type ->
                            FilterChip(
                                selected = selectedHairType == type,
                                onClick = { selectedHairType = type },
                                label = { Text(type.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("2. Comprimento atual", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HairLength.entries.forEach { len ->
                            FilterChip(
                                selected = selectedHairLength == len,
                                onClick = { selectedHairLength = len },
                                label = { Text(len.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("3. Características & Porosidade", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HairPorosity.entries.forEach { p ->
                            FilterChip(
                                selected = selectedPorosity == p,
                                onClick = { selectedPorosity = p },
                                label = { Text(p.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HairQuestionnaireOptions.characteristics.forEach { option ->
                            FilterChip(
                                selected = option in characteristics,
                                onClick = { characteristics = toggleMultiSelection(characteristics, option) },
                                label = { Text(option, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("4. Principais dificuldades", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HairQuestionnaireOptions.difficulties.forEach { option ->
                            FilterChip(
                                selected = option in difficulties,
                                onClick = { difficulties = toggleMultiSelection(difficulties, option) },
                                label = { Text(option, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("5. Hábitos atuais", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HairQuestionnaireOptions.habits.forEach { option ->
                            FilterChip(
                                selected = option in habits,
                                onClick = { habits = toggleMultiSelection(habits, option) },
                                label = { Text(option, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("6. Objetivo principal", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HairGoal.entries.forEach { goal ->
                            FilterChip(
                                selected = selectedGoal == goal,
                                onClick = { selectedGoal = goal },
                                label = { Text(goal.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("7. Preferências de rotina", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HairQuestionnaireOptions.preferences.forEach { option ->
                            FilterChip(
                                selected = option in preferences,
                                onClick = { preferences = toggleMultiSelection(preferences, option) },
                                label = { Text(option, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onSaveProfile(
                                displayName,
                                selectedHairType,
                                selectedHairLength,
                                selectedGoal,
                                selectedPorosity,
                                characteristics,
                                difficulties,
                                habits,
                                preferences
                            )
                        },
                        enabled = displayName.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("profile_save_button"),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("Guardar Questionário e Perfil")
                    }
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
                Column {
                    val isOwner = userEmail.equals("mcwhip085@gmail.com", ignoreCase = true) ||
                        userEmail.equals("gelsonchicotestudio@gmail.com", ignoreCase = true)
                    if (isOwner) {
                        ProfileLinkRow(Icons.Filled.AdminPanelSettings, "Painel Administrativo (Owner)") {
                            onNavigate(CapiloraDestination.ADMIN_PANEL)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    ProfileLinkRow(Icons.Filled.AutoAwesome, "Gerir Plano Premium") {
                        onNavigate(CapiloraDestination.PREMIUM)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileLinkRow(Icons.Filled.TrendingUp, "Ver Progresso de Crescimento") {
                        onNavigate(CapiloraDestination.PROGRESS)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileLinkRow(Icons.Filled.Bookmark, "Meus Favoritos") {
                        onNavigate(CapiloraDestination.FAVORITES)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileLinkRow(Icons.Filled.Settings, "Definições da Aplicação") {
                        onNavigate(CapiloraDestination.SETTINGS)
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("profile_sign_out_button"),
                shape = RoundedCornerShape(50)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Terminar Sessão")
            }
        }
    }
}

@Composable
private fun ProfileStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileLinkRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    onDarkModeChange: (Boolean) -> Unit,
    onDataSaverChange: (Boolean) -> Unit,
    onRemindersChange: (Boolean) -> Unit,
    onCompactCardsChange: (Boolean) -> Unit,
    onLanguageChange: (String) -> Unit,
    onSignOut: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Definições",
                subtitle = "Otimiza o Capilora para o teu estilo e telemóvel Android"
            )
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
                    Text("Idioma da Aplicação", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Escolhe o idioma principal da interface Capilora (PT, EN, FR)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val languages = listOf("pt" to "Português", "en" to "English", "fr" to "Français")
                        languages.forEach { (code, label) ->
                            FilterChip(
                                selected = preferences.languageCode == code,
                                onClick = { onLanguageChange(code) },
                                label = { Text(label) }
                            )
                        }
                    }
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
                Column {
                    SettingSwitchRow(
                        icon = Icons.Filled.DarkMode,
                        title = "Modo Escuro Botânico",
                        subtitle = "Alterna entre tema claro porcelana e tema escuro cacau.",
                        checked = preferences.darkModeEnabled,
                        onCheckedChange = onDarkModeChange,
                        testTag = "setting_dark_mode"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingSwitchRow(
                        icon = Icons.Filled.DataSaverOn,
                        title = "Poupança de Dados (Android Leve)",
                        subtitle = "Otimiza imagens em receitas e carregamento progressivo nos vídeos.",
                        checked = preferences.dataSaverEnabled,
                        onCheckedChange = onDataSaverChange,
                        testTag = "setting_data_saver"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingSwitchRow(
                        icon = Icons.Filled.ViewCompact,
                        title = "Cartões Compactos no Início",
                        subtitle = "Mostra vista mais direta e rápida do painel inicial.",
                        checked = preferences.compactCardsEnabled,
                        onCheckedChange = onCompactCardsChange,
                        testTag = "setting_compact_cards"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingSwitchRow(
                        icon = Icons.Filled.NotificationsActive,
                        title = "Lembretes da Rotina Capilar",
                        subtitle = "Ativa marcação de lembretes para etapas semanais do protocolo.",
                        checked = preferences.dailyRemindersEnabled,
                        onCheckedChange = onRemindersChange,
                        testTag = "setting_reminders"
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudDone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Firebase Auth, Firestore & Gemini IA Ativos",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "CAPILORA · Parte 6 completa · A beleza começa na raiz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("settings_sign_out_button"),
                shape = RoundedCornerShape(50)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Terminar Sessão")
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
