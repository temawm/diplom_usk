package com.diplom.food_visor.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.diplom.food_visor.ui.screen.camera.CameraScreen
import com.diplom.food_visor.ui.screen.history.HistoryScreen
import com.diplom.food_visor.ui.screen.profile.ProfileScreen
import com.diplom.food_visor.ui.screen.result.ResultScreen

@androidx.camera.core.ExperimentalGetImage
@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.Camera.route) {
        composable(Routes.Camera.route) {
            CameraScreen(
                onScanComplete  = { navController.navigate(Routes.Result.route) },
                onProfileClick  = { navController.navigate(Routes.Profile.route) },
                onHistoryClick  = { navController.navigate(Routes.History.route) }
            )
        }
        composable(Routes.Result.route) {
            ResultScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.Profile.route) {
            ProfileScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.History.route) {
            HistoryScreen(
                onBack      = { navController.popBackStack() },
                onScanClick = { navController.navigate(Routes.Result.route) }
            )
        }
    }
}
