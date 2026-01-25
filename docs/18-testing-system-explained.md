# Testing System Explained

This app uses several test types. Each one lives in a specific folder.

## Unit tests
- **What**: JVM tests without Android device.
- **Where**: `app/src/test/java/`
- **Frameworks**: JUnit, Turbine.
- **Example**: `HomeViewModelTest.kt`
- **Run**: `./gradlew test`

## Instrumented tests
- **What**: Runs on emulator/device.
- **Where**: `app/src/androidTest/java/`
- **Frameworks**: AndroidX Test, Espresso.
- **Example**: `ContentDaoTest.kt`
- **Run**: `./gradlew connectedDebugAndroidTest`

## UI tests (Compose)
- **What**: UI validation for Compose screens.
- **Where**: `app/src/androidTest/java/com/example/engagepulse/HomeScreenSmokeTest.kt`
- **Framework**: Compose UI Test

## DB tests
- **What**: Room DAO tests.
- **Where**: `app/src/androidTest/java/com/example/engagepulse/ContentDaoTest.kt`

## Integration tests
- **What**: End-to-end tests that include multiple layers.
- **Example**: `FirestoreSyncTest.kt` (uses Firebase emulators).

## Frameworks used
- **JUnit**: general unit testing.
- **AndroidX Test**: Android test runner.
- **Espresso**: view-level UI testing.
- **Compose Test**: Compose UI testing.
- **Turbine**: Flow testing.
- **UIAutomator**: system-level UI interactions (baseline profile module).

## How to debug failures
- Run a single test in Android Studio.
- Check Logcat for instrumentation logs.
- For unit tests, check stack trace output.
