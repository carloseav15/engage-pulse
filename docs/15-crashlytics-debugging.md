# Crashlytics Debugging

## Setup
- Crashlytics dependency: `app/build.gradle.kts` (`libs.firebase.crashlytics`)
- Gradle plugin: `alias(libs.plugins.crashlytics)`
- Implementation: `core-observability/src/main/java/com/example/engagepulse/observability/FirebaseCrashReporter.kt`
- Enabled in release only via manifest placeholder in `app/src/main/AndroidManifest.xml`.

## Debug vs Release behavior
- `EngagePulseApplication` calls `crashReporter.setEnabled(!BuildConfig.DEBUG)`.
- Debug builds do not send crash reports.

## Non-fatal logging
Use `CrashReporter.recordException()` for handled errors.
Used in:
- `CachedContentRepository`
- `ContentRemoteMediator`
- `CloudSyncManager`

## Forced crash example (debug only)
```kotlin
// Call from a debug-only button or test screen
throw RuntimeException("Crashlytics test crash")
```

## Non-fatal logging example (real code pattern)
```kotlin
crashReporter.recordException(
    throwable,
    mapOf("layer" to "repository", "operation" to "refresh"),
)
```

## How to verify in Firebase Console
1. Build a release variant (or enable Crashlytics in debug for testing).
2. Trigger a crash.
3. Open Firebase Console → Crashlytics → Issues.

## Common failure points
- Missing `google-services.json`.
- Crashlytics disabled in debug builds.
- No network access.

## How to debug
- Check Logcat for FirebaseCrashlytics messages.
- Verify `firebase_crashlytics_collection_enabled` placeholder in manifest.
