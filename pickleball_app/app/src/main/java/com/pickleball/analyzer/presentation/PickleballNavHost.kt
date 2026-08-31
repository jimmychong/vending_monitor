package com.pickleball.analyzer.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pickleball.analyzer.presentation.analysis.AnalysisScreen
import com.pickleball.analyzer.presentation.calibration.CalibrationScreen
import com.pickleball.analyzer.presentation.camera.CameraScreen
import com.pickleball.analyzer.presentation.home.HomeScreen
import com.pickleball.analyzer.presentation.navigation.Routes
import com.pickleball.analyzer.presentation.results.ResultsScreen

@Composable
fun PickleballNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onRecordGame = { navController.navigate(Routes.CAMERA) },
                onAnalyzeExisting = { navController.navigate(Routes.CAMERA) },
                onOpenSession = { sessionId ->
                    navController.navigate(Routes.results(sessionId))
                },
            )
        }

        composable(Routes.CAMERA) {
            CameraScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateCalibration = { navController.navigate(Routes.CALIBRATION) },
                onRecordingComplete = { sessionId ->
                    navController.navigate(Routes.analysis(sessionId)) {
                        popUpTo(Routes.CAMERA) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.CALIBRATION) {
            CalibrationScreen(
                onNavigateBack = { navController.popBackStack() },
                onConfirm = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.ANALYSIS,
            arguments = listOf(navArgument("sessionId") { type = NavType.LongType }),
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
            AnalysisScreen(
                onAnalysisComplete = {
                    navController.navigate(Routes.results(sessionId)) {
                        popUpTo(Routes.HOME)
                    }
                },
            )
        }

        composable(
            route = Routes.RESULTS,
            arguments = listOf(navArgument("sessionId") { type = NavType.LongType }),
        ) {
            ResultsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
