package com.example.engagepulse.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.engagepulse.BuildConfig
import com.example.engagepulse.ui.screens.CollectionDetailScreen
import com.example.engagepulse.ui.screens.CollectionsScreen
import com.example.engagepulse.ui.screens.DetailScreen
import com.example.engagepulse.ui.screens.FavoritesScreen
import com.example.engagepulse.ui.screens.HistoryScreen
import com.example.engagepulse.ui.screens.HomeScreen
import com.example.engagepulse.ui.screens.NotificationPreferencesScreen
import com.example.engagepulse.ui.screens.OnboardingScreen
import com.example.engagepulse.ui.screens.PremiumScreen
import com.example.engagepulse.ui.screens.RemoteConfigInspectorScreen
import com.example.engagepulse.ui.screens.SearchScreen
import com.example.engagepulse.ui.screens.SettingsScreen
import com.example.engagepulse.ui.screens.WebViewScreen
import com.example.engagepulse.ui.state.PremiumViewModel

@Composable
fun EngagePulseNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = EngagePulseDestinations.Home.route,
        modifier = modifier.testTag("nav_host"),
    ) {
        composable(EngagePulseDestinations.Onboarding.route) {
            OnboardingScreen(
                onFinish = {
                    navController.navigate(EngagePulseDestinations.Home.route) {
                        popUpTo(EngagePulseDestinations.Onboarding.route) { inclusive = true }
                    }
                },
            )
        }
        composable(EngagePulseDestinations.Home.route) {
            HomeScreen(
                onOpenDetail = { itemId ->
                    navController.navigate(EngagePulseDestinations.detailRoute(itemId))
                },
                onOpenFavorites = {
                    navController.navigate(EngagePulseDestinations.Favorites.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onOpenSearch = { query ->
                    navController.navigate(EngagePulseDestinations.searchRoute(query))
                },
                onOpenNotificationPrefs = {
                    navController.navigate(EngagePulseDestinations.NotificationPrefs.route)
                },
                onOpenCollections = {
                    navController.navigate(EngagePulseDestinations.Collections.route)
                },
                onOpenPremium = {
                    navController.navigate(EngagePulseDestinations.Premium.route)
                },
            )
        }
        composable(EngagePulseDestinations.Collections.route) {
            CollectionsScreen(
                onOpenCollection = { id ->
                    navController.navigate(EngagePulseDestinations.collectionRoute(id))
                },
            )
        }
        composable(
            route = EngagePulseDestinations.CollectionDetail.route,
            arguments =
                listOf(
                    navArgument(EngagePulseDestinations.CollectionDetail.argument) {
                        type = NavType.StringType
                    },
                ),
        ) {
            CollectionDetailScreen(
                onOpenDetail = { itemId ->
                    navController.navigate(EngagePulseDestinations.detailRoute(itemId))
                },
            )
        }
        composable(EngagePulseDestinations.NotificationPrefs.route) {
            NotificationPreferencesScreen(
                onDone = { navController.popBackStack() },
            )
        }
        composable(
            route = EngagePulseDestinations.Detail.route,
            arguments =
                listOf(
                    navArgument(EngagePulseDestinations.Detail.argument) {
                        type = NavType.StringType
                    },
                ),
            deepLinks =
                listOf(
                    navDeepLink {
                        uriPattern = "engagepulse://content/{itemId}"
                    },
                ),
        ) {
            DetailScreen(
                onOpenLink = { url ->
                    navController.navigate(EngagePulseDestinations.webViewRoute(url))
                },
                onOpenSection = { section ->
                    navController.navigate(EngagePulseDestinations.searchRoute(section))
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = EngagePulseDestinations.WebView.route,
            arguments =
                listOf(
                    navArgument(EngagePulseDestinations.WebView.argument) {
                        type = NavType.StringType
                    },
                ),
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
                },
            )
        }
        composable(EngagePulseDestinations.History.route) {
            HistoryScreen(
                onOpenDetail = { itemId ->
                    navController.navigate(EngagePulseDestinations.detailRoute(itemId))
                },
            )
        }
        composable(EngagePulseDestinations.Settings.route) {
            SettingsScreen(
                onOpenNotifications = {
                    navController.navigate(EngagePulseDestinations.NotificationPrefs.route) {
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(
            route = EngagePulseDestinations.Search.route,
            arguments =
                listOf(
                    navArgument(EngagePulseDestinations.Search.argument) {
                        type = NavType.StringType
                    },
                ),
        ) { backStackEntry ->
            SearchScreen(
                onOpenDetail = { itemId ->
                    navController.navigate(EngagePulseDestinations.detailRoute(itemId))
                },
            )
        }
        composable(EngagePulseDestinations.Premium.route) {
            val viewModel: PremiumViewModel = hiltViewModel()
            val isPremium by viewModel.isPremium.collectAsState()
            val isBusy by viewModel.isBusy.collectAsState()
            PremiumScreen(
                onStartTrial = viewModel::startTrial,
                onRestore = viewModel::restore,
                isPremium = isPremium,
                isBusy = isBusy,
            )
        }
        if (BuildConfig.DEBUG) {
            composable(EngagePulseDestinations.RemoteConfigInspector.route) {
                RemoteConfigInspectorScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
