package com.example.viajes_rutas.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.viajes_rutas.ui.login.LoginScreen
import com.example.viajes_rutas.ui.map.RouteMapScreen
import com.example.viajes_rutas.ui.routes.RoutesListScreen

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object RoutesList : Screen("routes_list")
    data object RouteMap : Screen("route_map")
}

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController, startDestination = Screen.Login.route) {

        composable(Screen.Login.route) {
            LoginScreen { username ->
                navController.navigate("${Screen.RoutesList.route}/${Uri.encode(username)}")
            }
        }

        composable(
            route = "${Screen.RoutesList.route}/{username}",
            arguments = listOf(navArgument("username") { type = NavType.StringType })
        ) { backStack ->
            val username = backStack.arguments?.getString("username") ?: ""
            RoutesListScreen(
                username = username,
                onOpenRoute = { id, name ->
                    navController.navigate(
                        "${Screen.RouteMap.route}/$id/${Uri.encode(name)}/${Uri.encode(username)}"
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "${Screen.RouteMap.route}/{routeId}/{routeName}/{username}",
            arguments = listOf(
                navArgument("routeId") { type = NavType.IntType },
                navArgument("routeName") { type = NavType.StringType },
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStack ->
            val routeId = backStack.arguments?.getInt("routeId") ?: -1
            val routeName = backStack.arguments?.getString("routeName") ?: ""
            val username = backStack.arguments?.getString("username") ?: ""
            RouteMapScreen(
                routeId = routeId,
                routeName = routeName,
                username = username,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
