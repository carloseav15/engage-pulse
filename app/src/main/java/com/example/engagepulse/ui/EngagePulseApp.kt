package com.example.engagepulse.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.engagepulse.ui.navigation.EngagePulseDestinations
import com.example.engagepulse.ui.navigation.EngagePulseNavGraph
import com.example.engagepulse.ui.state.AppStartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EngagePulseApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val startViewModel: AppStartViewModel = hiltViewModel()
    val onboarded by startViewModel.onboardingCompleted.collectAsState()
    val isDetail = currentRoute?.startsWith("detail/") == true
    val isWebView = currentRoute?.startsWith("webview/") == true
    val isSearch = currentRoute?.startsWith("search/") == true
    val isNotificationPrefs = currentRoute == EngagePulseDestinations.NotificationPrefs.route
    val isCollections = currentRoute == EngagePulseDestinations.Collections.route
    val isCollectionDetail = currentRoute?.startsWith("collection/") == true
    val isPremium = currentRoute == EngagePulseDestinations.Premium.route
    val isOnboarding = currentRoute == EngagePulseDestinations.Onboarding.route

    LaunchedEffect(onboarded) {
        if (!onboarded && !isOnboarding) {
            navController.navigate(EngagePulseDestinations.Onboarding.route) {
                popUpTo(EngagePulseDestinations.Home.route) { inclusive = true }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    if (
                        isDetail ||
                        isWebView ||
                        isSearch ||
                        isNotificationPrefs ||
                        isCollections ||
                        isCollectionDetail ||
                        isPremium
                    ) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = EngagePulseDestinations.titleForRoute(currentRoute),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        val subtitle =
                            when {
                                currentRoute == EngagePulseDestinations.Home.route -> "Daily brief"
                                currentRoute == EngagePulseDestinations.Favorites.route -> "Saved for later"
                                currentRoute == EngagePulseDestinations.History.route -> "Recently read"
                                currentRoute == EngagePulseDestinations.Onboarding.route -> "Personalize your feed"
                                currentRoute == EngagePulseDestinations.Collections.route -> "Curated sets"
                                currentRoute?.startsWith("collection/") == true -> "Saved collection"
                                currentRoute == EngagePulseDestinations.Premium.route -> "Upgrade experience"
                                else -> "Story"
                            }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
        bottomBar = {
            if (
                !isDetail &&
                !isWebView &&
                !isSearch &&
                !isOnboarding &&
                !isNotificationPrefs &&
                !isCollections &&
                !isCollectionDetail &&
                !isPremium
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    EngagePulseDestinations.mainDestinations.forEach { destination ->
                        val icon =
                            when (destination.route) {
                                EngagePulseDestinations.Home.route -> Icons.Rounded.Home
                                EngagePulseDestinations.Favorites.route -> Icons.Rounded.Bookmark
                                EngagePulseDestinations.History.route -> Icons.Rounded.History
                                else -> Icons.AutoMirrored.Rounded.LibraryBooks
                            }
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(EngagePulseDestinations.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(imageVector = icon, contentDescription = destination.label) },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { paddingValues ->
        EngagePulseNavGraph(
            navController = navController,
            modifier = Modifier.padding(paddingValues),
        )
    }
}
