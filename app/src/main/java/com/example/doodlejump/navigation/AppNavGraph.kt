package com.example.doodlejump.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.doodlejump.ui.screen.AchievementsScreen
import com.example.doodlejump.ui.screen.GameOverScreen
import com.example.doodlejump.ui.screen.GameScreen
import com.example.doodlejump.ui.screen.MenuScreen
import com.example.doodlejump.ui.screen.SettingsScreen
import com.example.doodlejump.viewmodel.AchievementViewModel
import com.example.doodlejump.viewmodel.GameViewModel
import com.example.doodlejump.viewmodel.SettingsViewModel

@Composable
fun AppNavGraph(navController: NavHostController) {
    val gameViewModel: GameViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    val achievementViewModel: AchievementViewModel = viewModel()

    var gameHeight by remember { mutableStateOf(0) }
    var gameScore by remember { mutableStateOf(0) }

    NavHost(navController = navController, startDestination = "menu") {
        composable("menu") {
            MenuScreen(
                onStartGame = { navController.navigate("game") },
                onSettings = { navController.navigate("settings") },
                onAchievements = { navController.navigate("achievements") }
            )
        }

        composable("game") {
            GameScreen(
                viewModel = gameViewModel,
                achievementViewModel = achievementViewModel,
                onGameOver = { height, score ->
                    gameHeight = height
                    gameScore = score
                    navController.navigate("gameOver") {
                        popUpTo("game") { inclusive = true }
                    }
                },
                onWin = {
                    navController.navigate("win") {
                        popUpTo("game") { inclusive = true }
                    }
                },
                onMenu = {
                    navController.navigate("menu") {
                        popUpTo("game") { inclusive = true }
                    }
                }
            )
        }

        composable("gameOver") {
            GameOverScreen(
                height = gameHeight,
                score = gameScore,
                onPlayAgain = {
                    navController.navigate("game") {
                        popUpTo("gameOver") { inclusive = true }
                    }
                },
                onMenu = {
                    navController.navigate("menu") {
                        popUpTo("gameOver") { inclusive = true }
                    }
                }
            )
        }

        composable("win") {
            GameOverScreen(
                height = gameHeight,
                score = gameScore,
                onPlayAgain = {
                    navController.navigate("game") {
                        popUpTo("win") { inclusive = true }
                    }
                },
                onMenu = {
                    navController.navigate("menu") {
                        popUpTo("win") { inclusive = true }
                    }
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("achievements") {
            AchievementsScreen(
                viewModel = achievementViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
