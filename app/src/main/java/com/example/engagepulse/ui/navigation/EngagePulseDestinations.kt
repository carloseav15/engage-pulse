package com.example.engagepulse.ui.navigation

sealed class EngagePulseDestination(val route: String, val label: String) {
    object Home : EngagePulseDestination("home", "Home")
    object Favorites : EngagePulseDestination("favorites", "Favorites")
    object Detail : EngagePulseDestination("detail/{itemId}", "Detail") {
        const val argument = "itemId"
    }
    object WebView : EngagePulseDestination("webview/{url}", "WebView") {
        const val argument = "url"
    }
}

object EngagePulseDestinations {
    val Home = EngagePulseDestination.Home
    val Favorites = EngagePulseDestination.Favorites
    val Detail = EngagePulseDestination.Detail
    val WebView = EngagePulseDestination.WebView

    val mainDestinations = listOf(Home, Favorites)

    fun detailRoute(itemId: String): String {
        val encoded = android.net.Uri.encode(itemId)
        return "detail/$encoded"
    }

    fun webViewRoute(url: String): String {
        val encoded = android.net.Uri.encode(url)
        return "webview/$encoded"
    }

    fun titleForRoute(route: String?): String = when {
        route == null -> "EngagePulse"
        route.startsWith("detail/") -> "Content Detail"
        route.startsWith("webview/") -> "Article"
        route == Home.route -> "EngagePulse"
        route == Favorites.route -> "Favorites"
        else -> "EngagePulse"
    }
}
