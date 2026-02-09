package com.dreamcanvas.app.presentation.navigation

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Home : Screen("home")
    object DreamEntry : Screen("dream_entry?dreamId={dreamId}") {
        fun createRoute(dreamId: String? = null) = "dream_entry?dreamId=${dreamId ?: ""}"
    }
    object Gallery : Screen("gallery")
    object Settings : Screen("settings")
    object DreamDetail : Screen("dream_detail/{dreamId}") {
        fun createRoute(dreamId: String) = "dream_detail/$dreamId"
    }
    object Onboarding : Screen("onboarding")
}
