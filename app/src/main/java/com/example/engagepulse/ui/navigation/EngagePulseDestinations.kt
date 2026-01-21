package com.example.engagepulse.ui.navigation

sealed class EngagePulseDestination(val route: String, val label: String) {
    object Home : EngagePulseDestination("home", "Home")
    object Favorites : EngagePulseDestination("favorites", "Favorites")
    object Detail : EngagePulseDestination("detail/{itemId}", "Detail") {
        const val argument = "itemId"
    }
}

object EngagePulseDestinations {
    val Home = EngagePulseDestination.Home
    val Favorites = EngagePulseDestination.Favorites
    val Detail = EngagePulseDestination.Detail

    val mainDestinations = listOf(Home, Favorites)

    fun detailRoute(itemId: String): String = "detail/$itemId"

    fun titleForRoute(route: String?): String = when {
        route == null -> "EngagePulse"
        route.startsWith("detail/") -> "Content Detail"
        route == Home.route -> "EngagePulse"
        route == Favorites.route -> "Favorites"
        else -> "EngagePulse"
    }
}
