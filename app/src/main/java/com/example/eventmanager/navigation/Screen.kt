package com.example.eventmanager.navigation

sealed class Screen(val route: String) {
    object Catalog : Screen("catalog")
    object Detail : Screen("detail/{eventId}") {
        fun createRoute(eventId: String) = "detail/$eventId"
    }
}
