# Full Project Explanation (Simple English)

This document explains the project in simple terms: what each part does, how data flows, and which technologies are used.

## 1) Big picture
EngagePulse is an Android app that shows a content feed, supports favorites, works offline, and runs A/B experiments for the favorite button. It also logs analytics events.

## 2) Architecture in a few words (layers)
The app uses MVVM with repositories:
- **UI (Compose)**: screens and UI components.
- **ViewModel**: holds UI state and actions.
- **Repository**: decides where data comes from (network or DB).
- **Data sources**: Retrofit for network, Room for local DB.

Typical flow:
UI → ViewModel → Repository → (Room + Retrofit) → Repository → ViewModel → UI.

## 3) Main data flow (feed)
1. Home UI asks the ViewModel for the feed.
2. The ViewModel observes paging data from the repository.
3. The repository uses **Paging 3** with **RemoteMediator**:
   - Fetches from network with Retrofit.
   - Stores results in Room.
   - UI reads from Room (offline-first).
4. If there is no internet, cached data is shown.

## 4) Technologies used (and why)
- **Kotlin**: main language.
- **Jetpack Compose + Material 3**: UI.
- **Navigation Compose**: navigation between screens.
- **ViewModel + StateFlow**: UI state handling.
- **Paging 3**: large lists with paging.
- **Room**: local database.
- **Retrofit + OkHttp + Moshi**: network + JSON.
- **The Guardian Open Platform**: content source (requires API key).
- **DataStore**: preferences and experiments.
- **Hilt**: dependency injection.
- **Coil**: image loading.
- **Firebase**: Auth, Firestore, Remote Config, Analytics, Crashlytics, Messaging.

## 5) Folder map (important parts)
- `app/src/main/java/com/example/engagepulse/`
  - `ui/` → screens and UI components.
  - `ui/state/` → ViewModels and UI state.
  - `ui/navigation/` → routes and navigation.
  - `data/` → network, local DB, repositories.
  - `domain/` → models and repository interface.
  - `analytics/` → analytics pipeline.
  - `di/` → Hilt module.

## 6) Main screens
- **Home** (`ui/screens/HomeScreen.kt`): feed + banners + actions.
- **Favorites** (`ui/screens/FavoritesScreen.kt`): favorites list.
- **Detail** (`ui/screens/DetailScreen.kt`): item detail and actions.

## 7) UI components
- **FeedCards** (`ui/components/FeedCards.kt`): main feed cards.
- **AsyncImageCard** (`ui/components/AsyncImageCard.kt`): image loader.
- **EngagePulseSectionHeader** (`ui/components/EngagePulseSectionHeader.kt`).

## 8) Data layer (network + local)
**Network**
- API: `GuardianApi` in `data/remote/EngagePulseApi.kt`.
- Endpoints: `/search` and `/{id}`.
- Mapping in `GuardianMappers.kt`.

**Local DB (Room)**
- DB: `ContentDatabase` (`data/local/ContentDatabase.kt`).
- Entities: `ContentEntity`, `RemoteKeys`, `FavoriteEntity`.
- DAO: `ContentDao`, `RemoteKeysDao`, `FavoriteDao`.

## 9) Repository
- **CachedContentRepository**: main repository with Room + RemoteMediator.

## 10) Experiments
- `ExperimentManager` in `data/experiment/ExperimentManager.kt`.
- Assigns variants A/B and logs exposure.

## 11) Retention
- `RecentContentManager` and `ReadingStreakManager` in `data/retention/`.

## 12) Analytics
- `AnalyticsPipeline` and `AnalyticsTracker` in `analytics/`.
- Logcat and Firebase trackers are supported.

## 13) Navigation
- `EngagePulseNavGraph` and `EngagePulseDestinations` in `ui/navigation/`.

## 14) Dependency Injection
- Hilt setup in `EngagePulseApplication` and `AppModule`.

## 15) What is placeholder
- Some UI controls are visual-only (e.g., some filters).
- Premium flow uses a fake billing client.

## 16) Where to start
1. `MainActivity.kt` → entry point
2. `EngagePulseApp.kt` → navigation and layout
3. `HomeScreen.kt` → UI + ViewModel
4. `CachedContentRepository.kt` → data flow
5. `ContentRemoteMediator.kt` → network sync
