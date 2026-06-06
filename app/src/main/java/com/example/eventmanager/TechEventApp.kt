package com.example.eventmanager

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.eventmanager.data.repository.EventRepository
import com.example.eventmanager.navigation.Screen
import com.example.eventmanager.ui.catalog.CatalogScreen
import com.example.eventmanager.ui.catalog.CatalogViewModel
import com.example.eventmanager.ui.detail.DetailScreen
import com.example.eventmanager.ui.detail.DetailViewModel
import com.example.eventmanager.data.local.ThemePreferences

@Composable
fun TechEventApp(
    repository: EventRepository,
    themePreferences: ThemePreferences,
    windowSizeClass: WindowSizeClass
) {
    val navController = rememberNavController()
    val isExpanded = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded

    if (isExpanded) {
        var selectedEventId by remember { mutableStateOf<String?>(null) }
        
        Row(modifier = Modifier.fillMaxSize()) {
            val catalogViewModel: CatalogViewModel = viewModel(
                factory = CatalogViewModel.Factory(repository, themePreferences)
            )
            CatalogScreen(
                viewModel = catalogViewModel,
                onEventClick = { selectedEventId = it },
                modifier = Modifier.weight(1f)
            )
            
            if (selectedEventId != null) {
                val detailViewModel: DetailViewModel = viewModel(
                    key = selectedEventId,
                    factory = DetailViewModel.Factory(repository, selectedEventId!!)
                )
                DetailScreen(
                    viewModel = detailViewModel,
                    onBackClick = { selectedEventId = null },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    } else {
        NavHost(navController = navController, startDestination = Screen.Catalog.route) {
            composable(Screen.Catalog.route) {
                val viewModel: CatalogViewModel = viewModel(
                    factory = CatalogViewModel.Factory(repository, themePreferences)
                )
                CatalogScreen(
                    viewModel = viewModel,
                    onEventClick = { eventId ->
                        navController.navigate(Screen.Detail.createRoute(eventId))
                    }
                )
            }
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                val eventId = backStackEntry.arguments?.getString("eventId") ?: return@composable
                val viewModel: DetailViewModel = viewModel(
                    factory = DetailViewModel.Factory(repository, eventId)
                )
                DetailScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
