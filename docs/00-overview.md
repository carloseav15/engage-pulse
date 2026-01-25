# Overview

## What the app does
EngagePulse is a news feed app. It pulls articles from The Guardian API, stores them locally, and shows them in a paged feed. It also tracks favorites, history, collections, and notifications.

## Key features
- Paged content feed with offline cache
- Favorites and history
- Collections
- Onboarding and preferences
- Notifications (daily brief + reminders)
- Experiments and analytics
- Widgets (recent content)
- Firebase sync and remote config

## User flows
1. App launch → Home feed loads
2. User opens an article → history and streak update
3. User toggles favorite → local DB update + optional reminder
4. User opens notification preferences → schedule updates
5. User opens Premium screen → fake billing flow

## High-level architecture (ASCII)
```
+-------------------+        +-------------------+
|   Compose UI      |        |   Android System  |
| (Screens/States)  |        | (Widgets/Workers) |
+---------+---------+        +---------+---------+
          |                            |
          v                            v
+-------------------+        +-------------------+
|    ViewModels     |        |    WorkManager    |
| (StateFlow)       |        |  (Background)     |
+---------+---------+        +---------+---------+
          |                            |
          v                            v
+-------------------+        +-------------------+
|   Repositories    |<------>|   Firebase SDKs   |
| (Data + Paging)   |        | (Auth/RC/etc.)    |
+---------+---------+        +-------------------+
          |
          v
+-------------------+
| Room Database     |
| (Entities/DAO)    |
+-------------------+
          |
          v
+-------------------+
| Guardian API      |
| (Retrofit/OkHttp) |
+-------------------+
```

## Data flow diagram (ASCII)
```
Guardian API -> Retrofit -> RemoteMediator/PagingSource -> Room
     ^                                                       |
     |                                                       v
     +------------------------------ UI Paging  <--- ViewModel
```

## How data moves from API → UI
1. UI calls `HomeViewModel` in `app/src/main/java/com/example/engagepulse/ui/state/HomeViewModel.kt`.
2. ViewModel requests data from `CachedContentRepository` in `app/src/main/java/com/example/engagepulse/data/repository/CachedContentRepository.kt`.
3. Repository uses `RemoteContentPagingSource` and `ContentRemoteMediator` to fetch from the Guardian API and store in Room.
4. Room emits paging data back to ViewModel, then to Compose UI.

## Example files to inspect
- API models and mapping: `app/src/main/java/com/example/engagepulse/data/remote/GuardianModels.kt`
- Network interface: `app/src/main/java/com/example/engagepulse/data/remote/EngagePulseApi.kt`
- Repository: `app/src/main/java/com/example/engagepulse/data/repository/CachedContentRepository.kt`
- Paging mediator: `app/src/main/java/com/example/engagepulse/data/repository/ContentRemoteMediator.kt`
- UI entry: `app/src/main/java/com/example/engagepulse/MainActivity.kt`
- Navigation: `app/src/main/java/com/example/engagepulse/ui/navigation/EngagePulseNavGraph.kt`

## How to verify end-to-end
- Run `./gradlew assembleDebug`.
- Launch the app and wait for the feed.
- Disable network and scroll the feed. Items should still load from cache.
- Toggle favorite, then open History screen. The item should appear.

## If it fails
- Check Guardian API key setup in `local.properties` or env var.
- Check logs for paging errors in Logcat.
- Verify Room database with `adb` or Android Studio Database Inspector.
