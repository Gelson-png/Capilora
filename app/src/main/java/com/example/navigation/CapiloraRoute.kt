package com.example.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.ui.graphics.vector.ImageVector

enum class CapiloraDestination(
    val route: String,
    val title: String,
    val sectionGroup: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Início", "Explorar", Icons.Filled.Home, Icons.Outlined.Home),
    RECIPES("recipes", "Receitas", "Explorar", Icons.Filled.Spa, Icons.Outlined.Spa),
    VIDEOS("videos", "Vídeos", "Explorar", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
    TIPS("tips", "Dicas", "Explorar", Icons.Filled.Lightbulb, Icons.Outlined.Lightbulb),
    PROTOCOL("protocol", "Meu Protocolo", "A Minha Rotina", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    PROGRESS("progress", "Progresso", "A Minha Rotina", Icons.Filled.TrendingUp, Icons.Outlined.TrendingUp),
    FAVORITES("favorites", "Favoritos", "A Minha Rotina", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    PREMIUM("premium", "Premium", "Boutique & Academia", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    STORE("store", "Loja", "Boutique & Academia", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
    COURSES("courses", "Cursos", "Boutique & Academia", Icons.Filled.School, Icons.Outlined.School),
    PROFILE("profile", "Perfil", "Conta", Icons.Filled.Person, Icons.Outlined.Person),
    ADMIN_PANEL("admin_panel", "Painel Admin", "Administração", Icons.Filled.Settings, Icons.Outlined.Settings),
    SETTINGS("settings", "Definições", "Conta", Icons.Filled.Settings, Icons.Outlined.Settings);

    companion object {
        val bottomBarItems: List<CapiloraDestination> = listOf(
            HOME, RECIPES, PROTOCOL, STORE, PROFILE
        )

        fun fromRoute(route: String?): CapiloraDestination =
            entries.firstOrNull { it.route == route } ?: HOME
    }
}
