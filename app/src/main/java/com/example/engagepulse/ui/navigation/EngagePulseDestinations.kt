package com.example.engagepulse.ui.navigation

sealed class EngagePulseDestination(val route: String, val label: String) {
    object Onboarding : EngagePulseDestination("onboarding", "Onboarding")

    object NotificationPrefs : EngagePulseDestination("notification_prefs", "Notifications")

    object Collections : EngagePulseDestination("collections", "Collections")

    object CollectionDetail : EngagePulseDestination("collection/{collectionId}", "Collection") {
        const val argument = "collectionId"
    }

    object Home : EngagePulseDestination("home", "Home")

    object Favorites : EngagePulseDestination("favorites", "Favorites")

    object History : EngagePulseDestination("history", "History")

    object Settings : EngagePulseDestination("settings", "Settings")

    object Detail : EngagePulseDestination("detail/{itemId}", "Detail") {
        const val argument = "itemId"
    }

    object WebView : EngagePulseDestination("webview/{url}", "WebView") {
        const val argument = "url"
    }

    object Search : EngagePulseDestination("search/{query}", "Search") {
        const val argument = "query"
    }

    object Premium : EngagePulseDestination("premium", "Premium")

    object RemoteConfigInspector : EngagePulseDestination("remote_config_inspector", "Remote Config")
}

object EngagePulseDestinations {
    val Onboarding = EngagePulseDestination.Onboarding
    val NotificationPrefs = EngagePulseDestination.NotificationPrefs
    val Collections = EngagePulseDestination.Collections
    val CollectionDetail = EngagePulseDestination.CollectionDetail
    val Home = EngagePulseDestination.Home
    val Favorites = EngagePulseDestination.Favorites
    val History = EngagePulseDestination.History
    val Settings = EngagePulseDestination.Settings
    val Detail = EngagePulseDestination.Detail
    val WebView = EngagePulseDestination.WebView
    val Search = EngagePulseDestination.Search
    val Premium = EngagePulseDestination.Premium
    val RemoteConfigInspector = EngagePulseDestination.RemoteConfigInspector

    val mainDestinations = listOf(Home, Favorites, History, Settings)

    fun detailRoute(itemId: String): String {
        val encoded = android.net.Uri.encode(itemId)
        return "detail/$encoded"
    }

    fun detailDeepLink(itemId: String): String {
        val encoded = android.net.Uri.encode(itemId)
        return "engagepulse://content/$encoded"
    }

    fun webViewRoute(url: String): String {
        val encoded = android.net.Uri.encode(url)
        return "webview/$encoded"
    }

    fun searchRoute(query: String): String {
        val encoded = android.net.Uri.encode(query.ifBlank { " " })
        return "search/$encoded"
    }

    fun collectionRoute(id: String): String {
        val encoded = android.net.Uri.encode(id)
        return "collection/$encoded"
    }

    fun titleForRoute(route: String?): String =
        when {
            route == null -> "EngagePulse"
            route == Onboarding.route -> "Welcome"
            route == NotificationPrefs.route -> "Notifications"
            route == Collections.route -> "Collections"
            route.startsWith("collection/") -> "Collection"
            route.startsWith("detail/") -> "Content Detail"
            route.startsWith("webview/") -> "Article"
            route.startsWith("search/") -> "Search"
            route == Premium.route -> "Premium"
            route == RemoteConfigInspector.route -> "Remote Config"
            route == Home.route -> "EngagePulse"
            route == Favorites.route -> "Favorites"
            route == History.route -> "History"
            route == Settings.route -> "Settings"
            else -> "EngagePulse"
        }
}
