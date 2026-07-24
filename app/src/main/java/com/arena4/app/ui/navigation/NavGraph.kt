package com.arena4.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.arena4.app.ui.screens.agent.AgentScreen
import com.arena4.app.ui.screens.battle.BattleScreen
import com.arena4.app.ui.screens.chat.ChatScreen
import com.arena4.app.ui.screens.home.HomeScreen
import com.arena4.app.ui.screens.leaderboard.LeaderboardScreen
import com.arena4.app.ui.screens.login.LoginScreen
import com.arena4.app.ui.screens.settings.SettingsScreen
import com.arena4.app.ui.screens.splash.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    const val CHAT = "chat/{modelId}?mode={mode}"
    const val BATTLE = "battle"
    const val AGENT = "agent"
    const val LEADERBOARD = "leaderboard"
    const val SETTINGS = "settings"

    fun chatRoute(modelId: String, mode: String = "direct") = "chat/$modelId?mode=$mode"
}

@Composable
fun ArenaNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToChat = { modelId, mode ->
                    navController.navigate(Routes.chatRoute(modelId, mode))
                },
                onNavigateToBattle = {
                    navController.navigate(Routes.BATTLE)
                },
                onNavigateToAgent = {
                    navController.navigate(Routes.AGENT)
                },
                onNavigateToLeaderboard = {
                    navController.navigate(Routes.LEADERBOARD)
                },
                onNavigateToSettings = {
                    navController.navigate(Routes.SETTINGS)
                }
            )
        }

        composable(
            route = Routes.CHAT,
            arguments = listOf(
                navArgument("modelId") { type = NavType.StringType; defaultValue = "" },
                navArgument("mode") { type = NavType.StringType; defaultValue = "direct" }
            )
        ) { backStackEntry ->
            val modelId = backStackEntry.arguments?.getString("modelId") ?: ""
            val mode = backStackEntry.arguments?.getString("mode") ?: "direct"
            ChatScreen(
                modelId = modelId,
                mode = mode,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.BATTLE) {
            BattleScreen(
                onBack = { navController.popBackStack() },
                onNavigateToChat = { modelId ->
                    navController.navigate(Routes.chatRoute(modelId))
                }
            )
        }

        composable(Routes.AGENT) {
            AgentScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.LEADERBOARD) {
            LeaderboardScreen(
                onBack = { navController.popBackStack() },
                onModelClick = { modelId ->
                    navController.navigate(Routes.chatRoute(modelId))
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
