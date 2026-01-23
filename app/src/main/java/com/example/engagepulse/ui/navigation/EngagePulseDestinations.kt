package com.example.engagepulse.ui.navigation

sealed class EngagePulseDestination(val route: String, val label: String) {
    object Home : EngagePulseDestination("home", "Home")
    object Favorites : EngagePulseDestination("favorites", "Favorites")
    object History : EngagePulseDestination("history", "History")
    object Detail : EngagePulseDestination("detail/{itemId}", "Detail") {
        const val argument = "itemId"
    }
    object WebView : EngagePulseDestination("webview/{url}", "WebView") {
        const val argument = "url"
    }
    object Search : EngagePulseDestination("search/{query}", "Search") {
        const val argument = "query"
    }
}

object EngagePulseDestinations {
    val Home = EngagePulseDestination.Home
    val Favorites = EngagePulseDestination.Favorites
    val History = EngagePulseDestination.History
    val Detail = EngagePulseDestination.Detail
    val WebView = EngagePulseDestination.WebView
    val Search = EngagePulseDestination.Search

    val mainDestinations = listOf(Home, Favorites, History)

    fun detailRoute(itemId: String): String {
        val encoded = android.net.Uri.encode(itemId)
        return "detail/$encoded"
    }

    fun webViewRoute(url: String): String {
        val encoded = android.net.Uri.encode(url)
        return "webview/$encoded"
    }

    fun searchRoute(query: String): String {
        val encoded = android.net.Uri.encode(query.ifBlank { " " })
        return "search/$encoded"
    }

    fun titleForRoute(route: String?): String = when {
        route == null -> "EngagePulse"
        route.startsWith("detail/") -> "Content Detail"
        route.startsWith("webview/") -> "Article"
        route.startsWith("search/") -> "Search"
        route == Home.route -> "EngagePulse"
        route == Favorites.route -> "Favorites"
        route == History.route -> "History"
        else -> "EngagePulse"
    }
}
