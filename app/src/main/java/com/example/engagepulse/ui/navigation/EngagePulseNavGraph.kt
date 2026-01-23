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
import com.example.engagepulse.ui.screens.HistoryScreen
import com.example.engagepulse.ui.screens.HomeScreen
import com.example.engagepulse.ui.screens.SearchScreen
import com.example.engagepulse.ui.screens.WebViewScreen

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
                },
                onOpenSearch = { query ->
                    navController.navigate(EngagePulseDestinations.searchRoute(query))
                }
            )
        }
        composable(
            route = EngagePulseDestinations.Detail.route,
            arguments = listOf(navArgument(EngagePulseDestinations.Detail.argument) {
                type = NavType.StringType
            })
        ) {
            DetailScreen(
                onOpenLink = { url ->
                    navController.navigate(EngagePulseDestinations.webViewRoute(url))
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = EngagePulseDestinations.WebView.route,
            arguments = listOf(navArgument(EngagePulseDestinations.WebView.argument) {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val rawUrl = backStackEntry.arguments?.getString(EngagePulseDestinations.WebView.argument).orEmpty()
            val url = android.net.Uri.decode(rawUrl)
            WebViewScreen(url = url)
        }
        composable(EngagePulseDestinations.Favorites.route) {
            FavoritesScreen(
                onOpenDetail = { itemId ->
                    navController.navigate(EngagePulseDestinations.detailRoute(itemId))
                },
                onBrowseFeed = {
                    navController.navigate(EngagePulseDestinations.Home.route) {
                        popUpTo(EngagePulseDestinations.Home.route) { inclusive = true }
                    }
                }
            )
        }
        composable(EngagePulseDestinations.History.route) {
            HistoryScreen(
                onOpenDetail = { itemId ->
                    navController.navigate(EngagePulseDestinations.detailRoute(itemId))
                }
            )
        }
        composable(
            route = EngagePulseDestinations.Search.route,
            arguments = listOf(navArgument(EngagePulseDestinations.Search.argument) {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            SearchScreen(
                onOpenDetail = { itemId ->
                    navController.navigate(EngagePulseDestinations.detailRoute(itemId))
                }
            )
        }
    }
}
