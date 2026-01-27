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
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.engagepulse.analytics.AnalyticsEvents
import com.example.engagepulse.analytics.AnalyticsParams
import com.example.engagepulse.di.AnalyticsEntryPoint
import com.example.engagepulse.ui.navigation.EngagePulseDestinations
import com.example.engagepulse.ui.navigation.EngagePulseNavGraph
import com.example.engagepulse.ui.state.AppStartViewModel
import dagger.hilt.android.EntryPointAccessors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EngagePulseApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val startViewModel: AppStartViewModel = hiltViewModel()
    val onboarded by startViewModel.onboardingCompleted.collectAsState()
    val onboardingReady by startViewModel.onboardingReady.collectAsState()
    val notificationsPrefsSeen by startViewModel.notificationsPrefsSeen.collectAsState()
    val context = LocalContext.current
    val analytics =
        remember {
            EntryPointAccessors.fromApplication(context, AnalyticsEntryPoint::class.java).analyticsTracker()
        }
    val isDetail = currentRoute?.startsWith("detail/") == true
    val isWebView = currentRoute?.startsWith("webview/") == true
    val isSearch = currentRoute?.startsWith("search/") == true
    val isNotificationPrefs = currentRoute == EngagePulseDestinations.NotificationPrefs.route
    val isCollections = currentRoute == EngagePulseDestinations.Collections.route
    val isCollectionDetail = currentRoute?.startsWith("collection/") == true
    val isPremium = currentRoute == EngagePulseDestinations.Premium.route
    val isOnboarding = currentRoute == EngagePulseDestinations.Onboarding.route
    val isRemoteConfigInspector = currentRoute == EngagePulseDestinations.RemoteConfigInspector.route
    var didRouteAwayFromPrefs by remember { mutableStateOf(false) }
    var initialRoute by remember { mutableStateOf<String?>(null) }
    var hasLeftInitialRoute by remember { mutableStateOf(false) }

    LaunchedEffect(onboarded, onboardingReady, isOnboarding) {
        // Avoid a false-negative race before DataStore emits the persisted value.
        if (onboardingReady && !onboarded && !isOnboarding) {
            navController.navigate(EngagePulseDestinations.Onboarding.route) {
                popUpTo(EngagePulseDestinations.Home.route) { inclusive = true }
            }
        }
    }

    LaunchedEffect(currentRoute) {
        if (initialRoute == null && currentRoute != null) {
            initialRoute = currentRoute
        } else if (initialRoute != null && currentRoute != null && currentRoute != initialRoute) {
            hasLeftInitialRoute = true
        }
    }

    LaunchedEffect(currentRoute, initialRoute, hasLeftInitialRoute, notificationsPrefsSeen, onboarded) {
        // Guard only the initial restored notification prefs route, not explicit later navigation.
        if (
            !didRouteAwayFromPrefs &&
            !hasLeftInitialRoute &&
            initialRoute == EngagePulseDestinations.NotificationPrefs.route &&
            currentRoute == EngagePulseDestinations.NotificationPrefs.route &&
            (notificationsPrefsSeen || onboarded)
        ) {
            didRouteAwayFromPrefs = true
            hasLeftInitialRoute = true
            navController.navigate(EngagePulseDestinations.Home.route) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(currentRoute) {
        val screenName =
            when {
                currentRoute == EngagePulseDestinations.Home.route -> "home"
                currentRoute == EngagePulseDestinations.Favorites.route -> "favorites"
                currentRoute == EngagePulseDestinations.History.route -> "history"
                currentRoute == EngagePulseDestinations.Settings.route -> "settings"
                currentRoute == EngagePulseDestinations.Collections.route -> "collections"
                currentRoute?.startsWith("collection/") == true -> "collection_detail"
                currentRoute?.startsWith("detail/") == true -> "detail"
                currentRoute?.startsWith("search/") == true -> "search"
                currentRoute?.startsWith("webview/") == true -> "webview"
                currentRoute == EngagePulseDestinations.Onboarding.route -> "onboarding"
                currentRoute == EngagePulseDestinations.NotificationPrefs.route -> "notifications"
                currentRoute == EngagePulseDestinations.Premium.route -> "premium"
                currentRoute == EngagePulseDestinations.RemoteConfigInspector.route -> "remote_config_inspector"
                else -> "unknown"
            }
        analytics.track(
            eventName = AnalyticsEvents.SCREEN_VIEW,
            params = mapOf(AnalyticsParams.SCREEN_NAME to screenName),
        )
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
                        isPremium ||
                        isRemoteConfigInspector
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
                                currentRoute == EngagePulseDestinations.Settings.route -> "Preferences"
                                currentRoute == EngagePulseDestinations.Onboarding.route -> "Personalize your feed"
                                currentRoute == EngagePulseDestinations.Collections.route -> "Curated sets"
                                currentRoute?.startsWith("collection/") == true -> "Saved collection"
                                currentRoute == EngagePulseDestinations.Premium.route -> "Upgrade experience"
                                currentRoute == EngagePulseDestinations.RemoteConfigInspector.route -> "Debug tools"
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
                !isPremium &&
                !isRemoteConfigInspector
            ) {
                NavigationBar(
                    modifier = Modifier.testTag("bottom_nav"),
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    EngagePulseDestinations.mainDestinations.forEach { destination ->
                        val icon =
                            when (destination.route) {
                                EngagePulseDestinations.Home.route -> Icons.Rounded.Home
                                EngagePulseDestinations.Favorites.route -> Icons.Rounded.Bookmark
                                EngagePulseDestinations.History.route -> Icons.Rounded.History
                                EngagePulseDestinations.Settings.route -> Icons.Rounded.Settings
                                else -> Icons.AutoMirrored.Rounded.LibraryBooks
                            }
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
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
