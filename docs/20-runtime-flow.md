# Runtime Flow (App Startup)

This doc explains what happens when the app starts.

## Step-by-step timeline
1. **Process starts**
   - Android launches the app process.

2. **Application created**
   - `EngagePulseApplication` runs in `app/src/main/java/com/example/engagepulse/EngagePulseApplication.kt`.
   - Hilt initializes DI graph.

3. **Firebase setup**
   - Crashlytics enabled/disabled via `CrashReporter.setEnabled(!BuildConfig.DEBUG)`.
   - Remote Config is initialized.

4. **Auth and sync**
   - `UserSessionManager.ensureSignedIn()` runs.
   - `CloudSyncManager.syncDown()` pulls Firestore data into Room.
   - `CloudSyncManager.startRealtimeSync()` starts listeners.

5. **Activity starts**
   - `MainActivity` sets Compose content.
   - `EngagePulseApp` renders navigation.

6. **UI state and paging**
   - `HomeViewModel` requests feed data.
   - Paging uses Room + RemoteMediator.

7. **UI renders**
   - Compose collects state and shows Home screen.

## Runtime dependency graph (simplified)
```
Application
  -> Hilt DI graph
  -> RemoteConfigManager
  -> UserSessionManager
  -> CloudSyncManager
Activity
  -> Compose UI
  -> ViewModels
  -> Repositories
  -> Room + Network
```

## How to debug startup issues
- Check Logcat for `StartupTimer` and `CloudSyncManager` logs.
- Breakpoint in `EngagePulseApplication.onCreate()`.
