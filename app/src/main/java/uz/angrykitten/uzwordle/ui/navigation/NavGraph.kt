package uz.angrykitten.uzwordle.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import uz.angrykitten.uzwordle.domain.model.GameMode
import uz.angrykitten.uzwordle.features.about.AboutScreen
import uz.angrykitten.uzwordle.features.game.GameScreen
import uz.angrykitten.uzwordle.features.home.HomeScreen
import uz.angrykitten.uzwordle.features.howtoplay.HowToPlayScreen
import uz.angrykitten.uzwordle.features.settings.SettingsScreen
import uz.angrykitten.uzwordle.features.statistics.StatisticsScreen
import uz.angrykitten.uzwordle.features.timeattack.TimeAttackScreen

object Routes {
    const val HOME = "home"
    const val GAME = "game"
    const val TIME_ATTACK = "time_attack"
    const val SETTINGS = "settings"
    const val STATISTICS = "statistics"
    const val HOW_TO_PLAY = "how_to_play"
    const val ABOUT = "about"
}

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn(animationSpec = tween(200)) },
        exitTransition = { fadeOut(animationSpec = tween(150)) },
        popEnterTransition = { fadeIn(animationSpec = tween(200)) },
        popExitTransition = { fadeOut(animationSpec = tween(150)) }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onStartGame = { mode ->
                    when (mode) {
                        GameMode.REGULAR -> navController.navigate(Routes.GAME)
                        GameMode.TIME_ATTACK -> navController.navigate(Routes.TIME_ATTACK)
                    }
                },
                onNavigateToSettings = {
                    navController.navigate(Routes.SETTINGS)
                },
                onNavigateToStats = {
                    navController.navigate(Routes.STATISTICS)
                },
                onNavigateToHowToPlay = {
                    navController.navigate(Routes.HOW_TO_PLAY)
                },
                onNavigateToAbout = {
                    navController.navigate(Routes.ABOUT)
                }
            )
        }

        composable(Routes.GAME) {
            GameScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
                onNavigateToStats = { navController.navigate(Routes.STATISTICS) }
            )
        }

        composable(Routes.TIME_ATTACK) {
            TimeAttackScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.STATISTICS) {
            StatisticsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HOW_TO_PLAY) {
            HowToPlayScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ABOUT) {
            AboutScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
