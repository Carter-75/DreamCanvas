package com.dreamcanvas.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.dreamcanvas.app.presentation.screens.auth.AuthScreen
import com.dreamcanvas.app.presentation.screens.home.HomeScreen
import com.dreamcanvas.app.presentation.screens.entry.DreamEntryScreen
import com.dreamcanvas.app.presentation.screens.gallery.GalleryScreen
import com.dreamcanvas.app.presentation.screens.settings.SettingsScreen

@Composable
fun DreamCanvasNavGraph(navController: NavHostController, startDestination: String) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Auth.route) {
            AuthScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToEntry = { dreamId ->
                    navController.navigate(Screen.DreamEntry.createRoute(dreamId))
                },
                onNavigateToGallery = {
                    navController.navigate(Screen.Gallery.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        composable(Screen.DreamEntry.route) { backStackEntry ->
            val dreamId = backStackEntry.arguments?.getString("dreamId")
            DreamEntryScreen(
                dreamId = dreamId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Gallery.route) {
            GalleryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.DreamDetail.route) { backStackEntry ->
            val dreamId = backStackEntry.arguments?.getString("dreamId") ?: return@composable
            com.dreamcanvas.app.presentation.screens.detail.DreamDetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id -> navController.navigate(Screen.DreamEntry.createRoute(id)) }
            )
        }
        composable(Screen.Onboarding.route) {
            com.dreamcanvas.app.presentation.screens.onboarding.OnboardingScreen(
                onFinish = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
