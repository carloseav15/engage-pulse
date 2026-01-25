# Quality, CI, and Testing

## CI pipeline
- GitHub Actions workflow: `.github/workflows/android.yml`
- Runs on push and PR to `main`.

## Gates
- `./gradlew clean assembleDebug test lintDebug ktlintCheck`

## ktlint
- Plugin configured in Gradle (`org.jlleitschuh.gradle.ktlint`).
- Run: `./gradlew ktlintCheck`

## Lint
- Run: `./gradlew lintDebug`
- Reports at `app/build/reports/lint-results-debug.html`

## Unit tests
- Location: `app/src/test/java/`
- Run: `./gradlew test`

## DB tests
- Instrumented tests in `app/src/androidTest/java/`
- Examples: `ContentDaoTest.kt`, `RemoteKeysDaoTest.kt`
- Run: `./gradlew connectedDebugAndroidTest`

## Compose UI tests
- Example: `app/src/androidTest/java/com/example/engagepulse/HomeScreenSmokeTest.kt`
- Uses Compose testing APIs.

## How to run locally
- `./gradlew clean assembleDebug`
- `./gradlew test`
- `./gradlew lintDebug`
- `./gradlew ktlintCheck`

## How to debug test failures
- Open the failing test file.
- Run a single test via Android Studio.
- Check Logcat for instrumented test failures.

## How CI enforces quality
- Any failure in the CI job blocks merge.
- Instrumented tests run only on workflow dispatch.
