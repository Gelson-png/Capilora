package com.example.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.auth.signOut
import com.example.data.model.ProtocolStage
import com.example.ui.components.AiAdvisorBottomSheet
import com.example.ui.components.CapiloraMascotImage
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ProtocolScreen
import com.example.ui.screens.RecipesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.TipsScreen
import com.example.ui.screens.VideosScreen
import com.example.viewmodel.CapiloraViewModel
import com.example.viewmodel.DataUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CapiloraAppShell(
    userEmail: String?,
    viewModel: CapiloraViewModel,
    onSignedOut: () -> Unit
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = CapiloraDestination.fromRoute(navBackStackEntry?.destination?.route)

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val protocolState by viewModel.protocolState.collectAsStateWithLifecycle()
    val growthState by viewModel.growthLogsState.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()
    val videoLikesState by viewModel.videoLikesState.collectAsStateWithLifecycle()
    val customTipsState by viewModel.customTipsState.collectAsStateWithLifecycle()
    val paymentRequestsState by viewModel.paymentRequestsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val adminContentState by viewModel.adminContentState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val aiAdvisorState by viewModel.aiAdvisorState.collectAsStateWithLifecycle()
    val isGeneratingProtocol by viewModel.isGeneratingProtocol.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var showAiAdvisorSheet by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    val userProfile = (profileState as? DataUiState.Success)?.data
    val isPremiumUser = userProfile?.planTier == "PREMIUM"
    val protocolSteps = (protocolState as? DataUiState.Success)?.data.orEmpty()
    val growthLogs = (growthState as? DataUiState.Success)?.data.orEmpty()
    val favorites = (favoritesState as? DataUiState.Success)?.data.orEmpty()
    val favoriteIds = remember(favorites) { favorites.map { it.itemId }.toSet() }
    val videoLikes = (videoLikesState as? DataUiState.Success)?.data.orEmpty()
    val likedVideoIds = remember(videoLikes) { videoLikes.map { it.videoId }.toSet() }
    val customTips = (customTipsState as? DataUiState.Success)?.data.orEmpty()
    val paymentRequests = (paymentRequestsState as? DataUiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? DataUiState.Success)?.data.orEmpty()

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    fun navigateTo(dest: CapiloraDestination) {
        if (currentDestination == dest) return
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun triggerSignOut() {
        signOut(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = onSignedOut
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.widthIn(max = 310.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp, horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CapiloraMascotImage(size = 58.dp)
                        Column {
                            Text(
                                text = "CAPILORA",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(id = R.string.app_slogan),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    val isOwnerOrAdmin = userEmail.equals("mcwhip085@gmail.com", ignoreCase = true) ||
                        userEmail.equals("gelsonchicotestudio@gmail.com", ignoreCase = true) ||
                        userEmail?.contains("admin", ignoreCase = true) == true

                    val groups = CapiloraDestination.entries.groupBy { it.sectionGroup }
                    groups.forEach { (groupTitle, destinations) ->
                        val visibleDestinations = if (isOwnerOrAdmin) {
                            destinations
                        } else {
                            destinations.filter { it != CapiloraDestination.ADMIN_PANEL }
                        }
                        if (visibleDestinations.isNotEmpty()) {
                            Text(
                                text = groupTitle.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 4.dp)
                            )
                            visibleDestinations.forEach { dest ->
                                val selected = currentDestination == dest
                                NavigationDrawerItem(
                                    label = { Text(dest.title) },
                                    selected = selected,
                                    onClick = {
                                        scope.launch { drawerState.close() }
                                        navigateTo(dest)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = null
                                        )
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag("drawer_nav_${dest.route}")
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 680.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = if (currentDestination == CapiloraDestination.HOME) {
                                    "CAPILORA"
                                } else {
                                    currentDestination.title
                                },
                                style = if (currentDestination == CapiloraDestination.HOME) {
                                    MaterialTheme.typography.headlineSmall
                                } else {
                                    MaterialTheme.typography.titleLarge
                                },
                                color = if (currentDestination == CapiloraDestination.HOME) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("top_bar_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Menu,
                                    contentDescription = stringResource(id = R.string.cd_open_menu)
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showAiAdvisorSheet = true },
                                modifier = Modifier.testTag("top_bar_ai_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = stringResource(id = R.string.cd_ai_assistant),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { showNotificationsDialog = true },
                                modifier = Modifier.testTag("top_bar_notifications_button")
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Filled.NotificationsActive,
                                    contentDescription = "Notificações",
                                    tint = if (notifications.any { !it.read }) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            IconButton(
                                onClick = { navigateTo(CapiloraDestination.FAVORITES) },
                                modifier = Modifier.testTag("top_bar_favorites_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = stringResource(id = R.string.nav_favorites),
                                    tint = if (currentDestination == CapiloraDestination.FAVORITES) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            CapiloraDestination.bottomBarItems.forEach { dest ->
                                val selected = currentDestination == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (dest == CapiloraDestination.PROTOCOL) "Protocolo" else dest.title,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("bottom_nav_${dest.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            Spacer(modifier = Modifier.height(8.dp))
                            CapiloraDestination.bottomBarItems.forEach { dest ->
                                val selected = currentDestination == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (dest == CapiloraDestination.PROTOCOL) "Protocolo" else dest.title,
                                            maxLines = 1
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = CapiloraDestination.HOME.route,
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxSize()
                        ) {
                            composable(CapiloraDestination.HOME.route) {
                                HomeScreen(
                                    userProfile = userProfile,
                                    protocolSteps = protocolSteps,
                                    growthLogs = growthLogs,
                                    favoritesCount = favorites.size,
                                    compactCards = preferences.compactCardsEnabled,
                                    onNavigate = { navigateTo(it) },
                                    onOpenAiAdvisor = { showAiAdvisorSheet = true }
                                )
                            }
                            composable(CapiloraDestination.RECIPES.route) {
                                RecipesScreen(
                                    favoriteIds = favoriteIds,
                                    isPremiumUser = isPremiumUser,
                                    dataSaverEnabled = preferences.dataSaverEnabled,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddRecipeToProtocol = { title, benefit ->
                                        viewModel.addProtocolStep(
                                            dayLabel = "Esta Semana",
                                            stage = ProtocolStage.HIDRATACAO,
                                            title = title,
                                            description = benefit,
                                            durationMinutes = 25
                                        )
                                    },
                                    onNavigatePremium = { navigateTo(CapiloraDestination.PREMIUM) }
                                )
                            }
                            composable(CapiloraDestination.VIDEOS.route) {
                                VideosScreen(
                                    favoriteIds = favoriteIds,
                                    likedVideoIds = likedVideoIds,
                                    isPremiumUser = isPremiumUser,
                                    dataSaverEnabled = preferences.dataSaverEnabled,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onToggleVideoLike = viewModel::toggleVideoLike,
                                    onNavigatePremium = { navigateTo(CapiloraDestination.PREMIUM) }
                                )
                            }
                            composable(CapiloraDestination.TIPS.route) {
                                TipsScreen(
                                    favoriteIds = favoriteIds,
                                    customTips = customTips,
                                    isPremiumUser = isPremiumUser,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddCustomTip = viewModel::addCustomTip,
                                    onUpdateCustomTip = viewModel::updateCustomTip,
                                    onDeleteCustomTip = viewModel::deleteCustomTip,
                                    onOpenAiAdvisor = { showAiAdvisorSheet = true },
                                    onNavigatePremium = { navigateTo(CapiloraDestination.PREMIUM) }
                                )
                            }
                            composable(CapiloraDestination.PROTOCOL.route) {
                                ProtocolScreen(
                                    protocolState = protocolState,
                                    isGeneratingProtocol = isGeneratingProtocol,
                                    onGenerateWithAi = viewModel::generateProtocolWithAi,
                                    onAddStep = viewModel::addProtocolStep,
                                    onUpdateStep = viewModel::updateProtocolStep,
                                    onToggleStep = viewModel::toggleProtocolStep,
                                    onDeleteStep = viewModel::deleteProtocolStep
                                )
                            }
                            composable(CapiloraDestination.PROGRESS.route) {
                                ProgressScreen(
                                    growthLogsState = growthState,
                                    onAddLog = viewModel::addGrowthLog,
                                    onDeleteLog = viewModel::deleteGrowthLog
                                )
                            }
                            composable(CapiloraDestination.FAVORITES.route) {
                                FavoritesScreen(
                                    favoritesState = favoritesState,
                                    onRemoveFavorite = { fav ->
                                        viewModel.toggleFavorite(
                                            itemId = fav.itemId,
                                            itemType = com.example.data.model.FavoriteItemType.fromRaw(fav.itemType),
                                            title = fav.title,
                                            subtitle = fav.subtitle,
                                            category = fav.category,
                                            currentlyFavorite = true
                                        )
                                    },
                                    onNavigate = { navigateTo(it) }
                                )
                            }
                            composable(CapiloraDestination.PREMIUM.route) {
                                PremiumScreen(
                                    planTier = userProfile?.planTier ?: "FREE",
                                    paymentRequests = paymentRequests,
                                    onSubmitPaymentRequest = viewModel::submitPaymentRequest
                                )
                            }
                            composable(CapiloraDestination.STORE.route) {
                                StoreScreen(
                                    favoriteIds = favoriteIds,
                                    paymentRequests = paymentRequests,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onSubmitPaymentRequest = viewModel::submitPaymentRequest
                                )
                            }
                            composable(CapiloraDestination.COURSES.route) {
                                CoursesScreen(
                                    favoriteIds = favoriteIds,
                                    paymentRequests = paymentRequests,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onSubmitPaymentRequest = viewModel::submitPaymentRequest
                                )
                            }
                            composable(CapiloraDestination.ADMIN_PANEL.route) {
                                AdminPanelScreen(
                                    userEmail = userEmail,
                                    adminContentState = adminContentState,
                                    adminUsersState = adminUsersState,
                                    paymentRequestsState = paymentRequestsState,
                                    onSaveContent = viewModel::saveAdminContent,
                                    onDeleteContent = viewModel::deleteAdminContent,
                                    onSuspendUser = viewModel::suspendUser,
                                    onApprovePayment = { reqId, uid, status ->
                                        viewModel.approvePaymentRequest(reqId, uid, status)
                                    }
                                )
                            }
                            composable(CapiloraDestination.PROFILE.route) {
                                ProfileScreen(
                                    userEmail = userEmail,
                                    userProfile = userProfile,
                                    protocolCount = protocolSteps.size,
                                    growthCount = growthLogs.size,
                                    favoritesCount = favorites.size,
                                    onSaveProfile = viewModel::saveProfile,
                                    onNavigate = { navigateTo(it) },
                                    onSignOut = ::triggerSignOut
                                )
                            }
                            composable(CapiloraDestination.SETTINGS.route) {
                                SettingsScreen(
                                    preferences = preferences,
                                    onDarkModeChange = viewModel::setDarkMode,
                                    onDataSaverChange = viewModel::setDataSaver,
                                    onRemindersChange = viewModel::setDailyReminders,
                                    onCompactCardsChange = viewModel::setCompactCards,
                                    onLanguageChange = viewModel::setLanguage,
                                    onSignOut = ::triggerSignOut
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAiAdvisorSheet) {
        AiAdvisorBottomSheet(
            advisorState = aiAdvisorState,
            onAsk = viewModel::askAiAdvisor,
            onDismiss = { showAiAdvisorSheet = false }
        )
    }

    if (showNotificationsDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = { Text("Notificações Capilora") },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (notifications.isEmpty()) {
                        Text(
                            text = "Sem novas notificações. As atualizações de conteúdos, compras, aprovações e lembretes aparecerão aqui.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        notifications.forEach { n ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (n.read) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = n.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(text = n.message, style = MaterialTheme.typography.bodySmall)
                                    if (!n.read) {
                                        TextButton(onClick = { viewModel.markNotificationRead(n.id) }) {
                                            Text("Marcar como lida")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showNotificationsDialog = false }) {
                    Text("Fechar")
                }
            }
        )
    }
}
