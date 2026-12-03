package com.upb.exploradornaturaleza.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.upb.exploradornaturaleza.ui.animales.AnimalesScreen
import com.upb.exploradornaturaleza.ui.explorador.ExploradorScreen

private const val RUTA_EXPLORADOR = "explorador"
private const val RUTA_ANIMALES = "animales"

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = RUTA_EXPLORADOR) {
        composable(RUTA_EXPLORADOR) {
            ExploradorScreen(onVerAnimales = { navController.navigate(RUTA_ANIMALES) })
        }
        composable(RUTA_ANIMALES) {
            AnimalesScreen(onVolver = { navController.popBackStack() })
        }
    }
}
