package com.magnata.oficina.ui

import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.magnata.oficina.ui.screens.ClientDetailScreen
import com.magnata.oficina.ui.screens.ClientsScreen
import com.magnata.oficina.ui.screens.EditClientScreen
import com.magnata.oficina.ui.screens.EditOrderScreen
import com.magnata.oficina.ui.screens.EditVehicleScreen

object Routes {
    const val Clients = "clients"
    const val ClientDetail = "clientDetail/{clientId}"
    const val EditClient = "editClient?clientId={clientId}"
    const val EditVehicle = "editVehicle?clientId={clientId}&vehicleId={vehicleId}"
    const val EditOrder = "editOrder?clientId={clientId}&vehicleId={vehicleId}&orderId={orderId}"
}

@Composable
fun MagnataRoot() {
    val navController: NavHostController = rememberNavController()
    Surface(color = MaterialTheme.colors.background) {
        NavHost(navController = navController, startDestination = Routes.Clients) {
            composable(Routes.Clients) { ClientsScreen(navController) }
            composable(
                route = Routes.ClientDetail,
                arguments = listOf(navArgument("clientId") { type = NavType.LongType })
            ) { backStackEntry ->
                val clientId = backStackEntry.arguments?.getLong("clientId") ?: 0L
                ClientDetailScreen(navController, clientId)
            }
            composable(
                route = Routes.EditClient,
                arguments = listOf(navArgument("clientId") { type = NavType.LongType; defaultValue = -1L })
            ) { backStackEntry ->
                val clientId = backStackEntry.arguments?.getLong("clientId") ?: -1L
                EditClientScreen(navController, clientId)
            }
            composable(
                route = Routes.EditVehicle,
                arguments = listOf(
                    navArgument("clientId") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("vehicleId") { type = NavType.LongType; defaultValue = -1L }
                )
            ) { bse ->
                val clientId = bse.arguments?.getLong("clientId") ?: -1L
                val vehicleId = bse.arguments?.getLong("vehicleId") ?: -1L
                EditVehicleScreen(navController, clientId, vehicleId)
            }
            composable(
                route = Routes.EditOrder,
                arguments = listOf(
                    navArgument("clientId") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("vehicleId") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("orderId") { type = NavType.LongType; defaultValue = -1L }
                )
            ) { bse ->
                val clientId = bse.arguments?.getLong("clientId") ?: -1L
                val vehicleId = bse.arguments?.getLong("vehicleId") ?: -1L
                val orderId = bse.arguments?.getLong("orderId") ?: -1L
                EditOrderScreen(navController, clientId, vehicleId, orderId)
            }
        }
    }
}

