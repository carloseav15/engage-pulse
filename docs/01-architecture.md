# Architecture

## MVVM + StateFlow in this repo
This app uses MVVM with Kotlin `StateFlow` for UI state. UI reads state from ViewModels. ViewModels call repositories. Repositories combine local DB and network.

## UI → ViewModel → Repository → Data
- UI: Compose screens in `app/src/main/java/com/example/engagepulse/ui/screens/`
- ViewModels: `app/src/main/java/com/example/engagepulse/ui/state/`
- Repositories: `app/src/main/java/com/example/engagepulse/data/repository/`
- Local data: Room in `app/src/main/java/com/example/engagepulse/data/local/`
- Network: Retrofit in `app/src/main/java/com/example/engagepulse/data/remote/`

## Package / module structure
- `app/` — main Android app
- `core-observability/` — logging + crash reporting abstractions
- `baselineprofile/` — baseline profile generation

Key packages inside `app`:
- `ui/` — Compose UI
- `ui/state/` — ViewModels + UI state
- `ui/navigation/` — Navigation routes and graph
- `data/` — data layer
- `domain/` — domain models and interfaces
- `di/` — Hilt modules
- `analytics/` — analytics pipeline
- `notifications/` — WorkManager + FCM
- `widgets/` — app widget

## Entry points
- Application class: `app/src/main/java/com/example/engagepulse/EngagePulseApplication.kt`
- Launcher activity: `app/src/main/java/com/example/engagepulse/MainActivity.kt`
- Compose root: `app/src/main/java/com/example/engagepulse/ui/EngagePulseApp.kt`
- Navigation graph: `app/src/main/java/com/example/engagepulse/ui/navigation/EngagePulseNavGraph.kt`

## Example trace: app open → feed loads
1. `MainActivity` sets Compose content with `EngagePulseApp`.
2. `EngagePulseApp` calls `EngagePulseNavGraph`.
3. Home route creates `HomeViewModel` via Hilt.
4. `HomeViewModel` requests paged data from `CachedContentRepository`.
5. Repository uses Room + Paging + RemoteMediator to load from DB and network.
6. Compose UI collects the paging data and renders `HomeScreen`.

## Example trace: favorite toggle
- UI calls `HomeViewModel.toggleFavorite(...)`.
- ViewModel updates DB through repository.
- Room updates paging source.
- UI recomposes with new favorite state.

## How to debug data flow
- Check logcat for errors from `AppLogger` in `core-observability`.
- Inspect Room DB with Android Studio Database Inspector.
- Put breakpoints in:
  - `HomeViewModel` in `app/src/main/java/com/example/engagepulse/ui/state/HomeViewModel.kt`
  - `CachedContentRepository` in `app/src/main/java/com/example/engagepulse/data/repository/CachedContentRepository.kt`
  - `ContentRemoteMediator` in `app/src/main/java/com/example/engagepulse/data/repository/ContentRemoteMediator.kt`

## Example code (10–30 lines)
From `app/src/main/java/com/example/engagepulse/ui/navigation/EngagePulseNavGraph.kt`:
```kotlin
NavHost(
    navController = navController,
    startDestination = EngagePulseDestinations.Home.route,
) {
    composable(EngagePulseDestinations.Home.route) {
        HomeScreen(
            onOpenDetail = { itemId ->
                navController.navigate(EngagePulseDestinations.detailRoute(itemId))
            },
            onOpenFavorites = {
                navController.navigate(EngagePulseDestinations.Favorites.route)
            },
        )
    }
}
```

## How to test architecture flow
- Unit tests: `app/src/test/java/com/example/engagepulse/HomeViewModelTest.kt`
- Instrumented tests: `app/src/androidTest/java/com/example/engagepulse/ContentDaoTest.kt`
