package com.example.engagepulse.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryBooks
import com.example.engagepulse.ui.navigation.EngagePulseDestinations
import com.example.engagepulse.ui.navigation.EngagePulseNavGraph

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EngagePulseApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isDetail = currentRoute?.startsWith("detail/") == true
    val isWebView = currentRoute?.startsWith("webview/") == true
    val isSearch = currentRoute?.startsWith("search/") == true

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    if (isDetail || isWebView || isSearch) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = EngagePulseDestinations.titleForRoute(currentRoute),
                            style = MaterialTheme.typography.titleLarge
                        )
                        val subtitle = when {
                            currentRoute == EngagePulseDestinations.Home.route -> "Daily brief"
                            currentRoute == EngagePulseDestinations.Favorites.route -> "Saved for later"
                            currentRoute == EngagePulseDestinations.History.route -> "Recently read"
                            else -> "Story"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (!isDetail && !isWebView && !isSearch) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    EngagePulseDestinations.mainDestinations.forEach { destination ->
                        val icon = when (destination.route) {
                            EngagePulseDestinations.Home.route -> Icons.Rounded.Home
                            EngagePulseDestinations.Favorites.route -> Icons.Rounded.Bookmark
                            EngagePulseDestinations.History.route -> Icons.Rounded.History
                            else -> Icons.Rounded.LibraryBooks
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
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        EngagePulseNavGraph(
            navController = navController,
            modifier = Modifier.padding(paddingValues)
        )
    }
}
