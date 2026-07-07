package com.vending.inventory.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vending.inventory.ui.camera.CameraScreen
import com.vending.inventory.ui.navigation.Routes
import com.vending.inventory.ui.results.ResultsScreen

@Composable
fun VendingInventoryApp() {
  val navController = rememberNavController()

  NavHost(navController = navController, startDestination = Routes.CAMERA) {
    composable(Routes.CAMERA) {
      CameraScreen(
          onPhotoCaptured = { imagePath ->
            navController.navigate(Routes.results(imagePath))
          },
      )
    }

    composable(
        route = Routes.RESULTS,
        arguments = listOf(navArgument("imagePath") { type = NavType.StringType }),
    ) { backStackEntry ->
      val imagePath =
          backStackEntry.arguments?.getString("imagePath")?.let { Routes.decodeImagePath(it) }
              ?: return@composable

      ResultsScreen(
          imagePath = imagePath,
          onBack = { navController.popBackStack() },
      )
    }
  }
}
