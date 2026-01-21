package com.example.engagepulse.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.engagepulse.ui.screens.DetailScreen
import com.example.engagepulse.ui.screens.FavoritesScreen
import com.example.engagepulse.ui.screens.HomeScreen

@Composable
fun EngagePulseNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = EngagePulseDestinations.Home.route,
        modifier = modifier
    ) {
        composable(EngagePulseDestinations.Home.route) {
            HomeScreen(
                onOpenDetail = { itemId ->
                    navController.navigate(EngagePulseDestinations.detailRoute(itemId))
                },
                onOpenFavorites = {
                    navController.navigate(EngagePulseDestinations.Favorites.route)
                }
            )
        }
        composable(
            route = EngagePulseDestinations.Detail.route,
            arguments = listOf(navArgument(EngagePulseDestinations.Detail.argument) {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString(EngagePulseDestinations.Detail.argument).orEmpty()
            DetailScreen(
                itemId = if (itemId.isBlank()) "offline-ready" else itemId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(EngagePulseDestinations.Favorites.route) {
            FavoritesScreen(
                onOpenDetail = { itemId ->
                    navController.navigate(EngagePulseDestinations.detailRoute(itemId))
                }
            )
        }
    }
}
