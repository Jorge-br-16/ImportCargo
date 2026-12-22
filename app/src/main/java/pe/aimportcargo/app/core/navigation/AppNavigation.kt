package pe.aimportcargo.app.core.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pe.aimportcargo.app.feature.auth.LoginScreen
import pe.aimportcargo.app.feature.courier.CourierHomeScreen
import pe.aimportcargo.app.feature.setup.SetupScreen
import pe.aimportcargo.app.feature.supervisor.MapViewScreen
import pe.aimportcargo.app.feature.supervisor.SupervisorHomeScreen

@Composable
fun AppNavigation(firebaseConfigured: Boolean) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = { role ->
                    if (role == "supervisor") {
                        navController.navigate("supervisor") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        navController.navigate("courier/$role") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                },
                onNavigateToSetup = {
                    navController.navigate("configuracion")
                }
            )
        }

        composable(
            route = "courier/{userRole}",
            arguments = listOf(navArgument("userRole") { type = NavType.StringType; defaultValue = "courier" })
        ) { backStackEntry ->
            val userRole = backStackEntry.arguments?.getString("userRole") ?: "courier"
            CourierHomeScreen(
                userRole = userRole,
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("supervisor") {
            SupervisorHomeScreen(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("supervisor") { inclusive = true }
                    }
                },
                onOpenMap = { tracking, client, address, district, status, originAddress ->
                    val encTracking = Uri.encode(tracking)
                    val encClient = Uri.encode(client)
                    val encAddress = Uri.encode(address)
                    val encDistrict = Uri.encode(district)
                    val encStatus = Uri.encode(status)
                    val encOrigin = Uri.encode(originAddress)
                    navController.navigate("map_view/$encTracking/$encClient/$encAddress/$encDistrict/$encStatus/$encOrigin")
                }
            )
        }

        composable(
            route = "map_view/{tracking}/{client}/{address}/{district}/{status}/{originAddress}",
            arguments = listOf(
                navArgument("tracking") { type = NavType.StringType },
                navArgument("client") { type = NavType.StringType },
                navArgument("address") { type = NavType.StringType },
                navArgument("district") { type = NavType.StringType },
                navArgument("status") { type = NavType.StringType },
                navArgument("originAddress") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val tracking = Uri.decode(backStackEntry.arguments?.getString("tracking") ?: "")
            val client = Uri.decode(backStackEntry.arguments?.getString("client") ?: "")
            val address = Uri.decode(backStackEntry.arguments?.getString("address") ?: "")
            val district = Uri.decode(backStackEntry.arguments?.getString("district") ?: "")
            val status = Uri.decode(backStackEntry.arguments?.getString("status") ?: "")
            val originAddress = Uri.decode(backStackEntry.arguments?.getString("originAddress") ?: "Almacén Central (Av. Argentina 1450, Lima)")

            MapViewScreen(
                trackingCode = tracking,
                clientName = client,
                address = address,
                district = district,
                status = status,
                originAddress = originAddress,
                onBack = { navController.popBackStack() }
            )
        }

        composable("configuracion") {
            SetupScreen(
                firebaseConfigured = firebaseConfigured,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
