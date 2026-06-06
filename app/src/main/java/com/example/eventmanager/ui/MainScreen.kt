package com.example.eventmanager.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.eventmanager.data.repository.EventRepository
import com.example.eventmanager.data.local.ThemePreferences
import com.example.eventmanager.navigation.Screen
import com.example.eventmanager.ui.catalog.CatalogScreen
import com.example.eventmanager.ui.catalog.CatalogViewModel
import com.example.eventmanager.ui.detail.DetailScreen
import com.example.eventmanager.ui.detail.DetailViewModel
import com.example.eventmanager.ui.settings.SettingsScreen
import com.example.eventmanager.ui.settings.SettingsViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument

@Composable
fun MainScreen(repository: EventRepository, themePreferences: ThemePreferences) {
    val navController = rememberNavController()
    val items = listOf(
        Triple("Eventos", Screen.Catalog.route, Icons.Default.DateRange),
        Triple("Favoritos", "favorites", Icons.Default.Favorite),
        Triple("Configuración", "settings", Icons.Default.Settings)
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0D1B2A),
                contentColor = Color.White
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { (label, route, icon) ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        selected = currentDestination?.hierarchy?.any { it.route == route } == true,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color(0xFF1A237E)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Catalog.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Catalog.route) {
                val catalogViewModel: CatalogViewModel = viewModel(
                    factory = CatalogViewModel.Factory(repository, themePreferences)
                )
                CatalogScreen(
                    viewModel = catalogViewModel,
                    onEventClick = { eventId ->
                        navController.navigate(Screen.Detail.createRoute(eventId))
                    }
                )
            }
            composable("favorites") {
                val catalogViewModel: CatalogViewModel = viewModel(
                    factory = CatalogViewModel.Factory(repository, themePreferences)
                )
                
                // Aplicamos el filtro de favoritos al entrar a esta sección
                LaunchedEffect(Unit) {
                    catalogViewModel.setFavoritesMode(true)
                }

                CatalogScreen(
                    viewModel = catalogViewModel,
                    onEventClick = { eventId ->
                        navController.navigate(Screen.Detail.createRoute(eventId))
                    }
                )
            }
            composable("settings") {
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.Factory(themePreferences)
                )
                SettingsScreen(viewModel = settingsViewModel)
            }
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                val eventId = backStackEntry.arguments?.getString("eventId") ?: return@composable
                val detailViewModel: DetailViewModel = viewModel(
                    factory = DetailViewModel.Factory(repository, eventId)
                )
                DetailScreen(
                    viewModel = detailViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
