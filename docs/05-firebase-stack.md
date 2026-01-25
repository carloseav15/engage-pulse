# Firebase Stack

This project uses Firebase for Auth, Firestore, Remote Config, Analytics, Crashlytics, and FCM.

## Firebase project setup (baseline)
- Place `google-services.json` at `app/google-services.json` (do not commit it).
- Template file: `app/google-services.json.template`.
- Gradle plugin: `app/build.gradle.kts` (`alias(libs.plugins.google.services)` and `alias(libs.plugins.crashlytics)`).

## Firebase Auth (Anonymous)
### What it is
Anonymous auth gives each user a UID without requiring login.

### Why used
Firestore data is stored under a user document. UID scopes data per user.

### Where configured
- Gradle: `app/build.gradle.kts` → `libs.firebase.auth`
- Auth manager: `app/src/main/java/com/example/engagepulse/data/sync/UserSessionManager.kt`

### Key config values
- Firebase project in `google-services.json`

### Data flow
`UserSessionManager.ensureSignedIn()` → `FirebaseAuth.signInAnonymously()` → UID stored in memory.

### How to test manually
- Clear app data and launch.
- App should sign in anonymously on startup.

### Verify in Firebase Console
- Firebase Console → Authentication → Users → new anonymous user appears.

### Common failure points
- Missing `google-services.json`
- Auth disabled in Firebase Console

### Debugging
- Add logs around `UserSessionManager.ensureSignedIn()`.
- Check Logcat for FirebaseAuth errors.

### Integration
- Used by `CloudSyncManager` to scope Firestore collections.

## Firestore
### What it is
Cloud NoSQL database for sync.

### Why used
Sync favorites and collections across devices.

### Where configured
- Gradle: `app/build.gradle.kts` → `libs.firebase.firestore`
- Sync logic: `app/src/main/java/com/example/engagepulse/data/sync/CloudSyncManager.kt`

### Key config values
Collections in code (constants in `CloudSyncManager`):
- `users/{uid}/collections/{collectionId}`
- `users/{uid}/collections/{collectionId}/items/{contentId}`
- `users/{uid}/favorites/{contentId}`

### Data flow
- App starts → `CloudSyncManager.syncDown()` → populate Room.
- Real-time listeners update Room when Firestore changes.
- Local writes push to Firestore in `CloudSyncManager`.

### How to test manually
- Enable Firestore in Firebase Console.
- Run app, add a favorite, then check Firestore document.

### Verify in Firebase Console
- Firestore → Data → see user document under `users`.

### Common failure points
- Firestore rules block access
- Offline device without cache
- Missing Auth UID

### Debugging
- Check Logcat for `CloudSyncManager` errors.
- Verify listener callbacks execute.
- Use Firebase emulator for local tests (see README).

### Integration
- Syncs with Room database tables.

## Remote Config
### What it is
Remote flags and parameters.

### Why used
Control experiments and UI flags without app updates.

### Where configured
- Gradle: `app/build.gradle.kts` → `libs.firebase.config`
- Manager: `app/src/main/java/com/example/engagepulse/data/experiment/RemoteConfigManager.kt`

### Key config values
In `RemoteConfigManager`:
- `KEY_EXPERIMENTS_ENABLED`
- `KEY_EXPERIMENTS_KILL_SWITCH`
- `KEY_HOME_ROLLOUT_PERCENT`
- `KEY_SHOW_SPONSORED`
- `KEY_FEED_DENSITY`

### Data flow
- `EngagePulseApplication.onCreate()` → `remoteConfigManager.initialize()`
- `fetchAndActivate()` → `updateFlags()` → ViewModels read `flagsFlow`

### How to test manually
- Set defaults in Firebase Console.
- Launch app and verify UI changes (e.g., sponsored cards).

### Verify in Firebase Console
- Remote Config → Config parameters match keys above.

### Common failure points
- Missing defaults
- Fetch interval too long
- Flags not used in UI

### Debugging
- Add logs in `RemoteConfigManager.updateFlags()`.
- Use `fetchAndActivate()` result in Logcat.

### Integration
- Flags used in `HomeViewModel` and `ExperimentManager`.

## Analytics
### What it is
Event tracking.

### Why used
Measure user behavior and experiments.

### Where configured
- Gradle: `app/build.gradle.kts` → `libs.firebase.analytics`
- Tracker: `app/src/main/java/com/example/engagepulse/analytics/FirebaseAnalyticsTracker.kt`
- Pipeline: `app/src/main/java/com/example/engagepulse/analytics/AnalyticsPipeline.kt`

### Key config values
Event names and schema in:
- `app/src/main/java/com/example/engagepulse/analytics/AnalyticsSchema.kt`
- `docs/ANALYTICS_EVENTS.md`

### Data flow
UI → `AnalyticsPipeline.track(...)` → `FirebaseAnalyticsTracker.logEvent(...)`

### How to test manually
- Trigger actions (open content, favorite, search).
- Check Logcat (if using `LogcatAnalyticsTracker`) or Firebase DebugView.

### Verify in Firebase Console
- Analytics → DebugView (enable debug mode)

### Common failure points
- Missing event params
- Invalid event names

### Debugging
- Add logs in `AnalyticsPipeline`.
- Use Firebase DebugView.

### Integration
- Used by experiments, onboarding, feed actions.

## Crashlytics
### What it is
Crash and non-fatal error reporting.

### Why used
Track runtime errors in production.

### Where configured
- Gradle: `app/build.gradle.kts` → `libs.firebase.crashlytics`
- Core implementation: `core-observability/src/main/java/com/example/engagepulse/observability/FirebaseCrashReporter.kt`
- Manifest placeholder: `app/src/main/AndroidManifest.xml` (`firebase_crashlytics_collection_enabled`)

### Key config values
- `manifestPlaceholders["crashlyticsEnabled"]` in build types.

### Data flow
`AppLogger` / `CrashReporter` → `FirebaseCrashReporter.recordException()`

### How to test manually
- Force a crash in debug (Crashlytics disabled by default).
- In release, enable and check console.

### Verify in Firebase Console
- Crashlytics → Issues

### Common failure points
- Crashlytics disabled in debug builds
- Missing google-services.json

### Debugging
- Check `CrashReporter.setEnabled(!BuildConfig.DEBUG)` in `EngagePulseApplication`.

### Integration
- Used by repository and sync layers.

## Firebase Cloud Messaging (FCM)
### What it is
Push notifications.

### Why used
Deliver remote notifications to the app.

### Where configured
- Gradle: `app/build.gradle.kts` → `libs.firebase.messaging`
- Service: `app/src/main/java/com/example/engagepulse/notifications/FcmNotificationService.kt`
- Manifest registration: `app/src/main/AndroidManifest.xml`

### Key config values
- FCM sender ID in `google-services.json`

### Data flow
FCM → `FcmNotificationService.onMessageReceived()` → notification UI

### How to test manually
- Use Firebase Console → Cloud Messaging → send test message.

### Verify in Firebase Console
- Cloud Messaging → delivery reports

### Common failure points
- Missing notification permission (Android 13+)
- App not registered with Firebase

### Debugging
- Check Logcat in `FcmNotificationService`.
- Verify device token in Firebase logs.

### Integration
- Notifications use `NotificationChannels` and WorkManager.

## End-to-end example: experiment exposure
1. Remote Config sets `experiments_enabled=true` and `home_experiment_rollout_percent`.
2. `RemoteConfigManager` updates `flagsFlow`.
3. `ExperimentManager` reads flags and assigns a variant.
4. `AnalyticsPipeline` logs `experiment_exposure`.
5. Firebase Analytics receives the event.
