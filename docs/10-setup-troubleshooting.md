# Setup and Troubleshooting

## Setup steps
1. Install Android Studio (2024.2+ recommended).
2. Install JDK 17.
3. Install Android SDK (API 36) via Android Studio.
4. Sync Gradle with `./gradlew tasks` or via Android Studio.

## Secrets and Firebase setup
- Guardian API key:
  - Add to `local.properties`: `GUARDIAN_API_KEY=your_key_here`
  - Or export env var: `export GUARDIAN_API_KEY=your_key_here`
- Firebase:
  - Download `google-services.json` from Firebase Console.
  - Save at `app/google-services.json` (do not commit).

## Debug vs release notes
- Crashlytics is disabled in debug builds.
- Release builds enable Crashlytics mapping upload.
- Remote Config fetch interval is 3600 seconds.

## Troubleshooting

### Remote Config not updating
- Ensure Firebase Remote Config is enabled.
- Check `RemoteConfigManager.initialize()` in `app/src/main/java/com/example/engagepulse/data/experiment/RemoteConfigManager.kt`.
- Verify keys exist in Firebase Console.
- Use Logcat to check `fetchAndActivate()` results.

### Crashlytics not reporting
- Crashlytics disabled in debug. Test on release build.
- Check `manifestPlaceholders["crashlyticsEnabled"]` in `app/build.gradle.kts`.
- Verify `google-services.json` is present.

### FCM push not arriving
- Confirm notification permission on device (Android 13+).
- Verify service in `app/src/main/AndroidManifest.xml`:
  - `.notifications.FcmNotificationService`
- Send test message from Firebase Console.

### Firestore sync not working
- Ensure Auth is enabled and user is signed in.
- Check Firestore rules for access.
- Inspect `CloudSyncManager` logs.
- Use Firebase emulators if running locally.

### Paging feed is empty
- Missing Guardian API key.
- `CachedContentRepository.refresh()` skips network when key is blank.
- Check Room DB for stored items.
- Check Logcat for errors in `ContentRemoteMediator`.

### Build fails on CI
- Ensure JDK 17 is installed.
- Ensure `google-services.json` is not required for CI if tests don’t touch Firebase.
- Run `./gradlew clean assembleDebug test lintDebug ktlintCheck` locally.
