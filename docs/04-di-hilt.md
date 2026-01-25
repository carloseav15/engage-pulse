# Dependency Injection (Hilt)

## What it is
Hilt is a DI framework for Android. It creates objects and provides them where needed.

## Why this project uses it
- Centralized object creation
- Clear dependencies
- Easier testing

## Where it is configured
- App class: `app/src/main/java/com/example/engagepulse/EngagePulseApplication.kt`
- Hilt module: `app/src/main/java/com/example/engagepulse/di/AppModule.kt`
- Gradle plugin: `app/build.gradle.kts` (`alias(libs.plugins.hilt)`)

## Modules and scopes
- `AppModule` provides singletons for network, database, and Firebase.
- Scopes are defined using `@Singleton` in `AppModule`.

## ViewModel injection
ViewModels use `@HiltViewModel` and constructor injection. Inspect:
- `app/src/main/java/com/example/engagepulse/ui/state/HomeViewModel.kt`
- `app/src/main/java/com/example/engagepulse/ui/state/DetailViewModel.kt`

## Worker injection
WorkManager uses Hilt with `HiltWorkerFactory`.
- App class implements `Configuration.Provider`.
- See `EngagePulseApplication.kt`.

## Widget/background injection
Widgets use EntryPoints because they are created by the system.
- `WidgetEntryPoint` in `app/src/main/java/com/example/engagepulse/di/WidgetEntryPoint.kt`
- `RecentContentWidgetProvider` uses `EntryPointAccessors`.

## EntryPoints usage
`AnalyticsEntryPoint` provides analytics for Compose root:
- `app/src/main/java/com/example/engagepulse/di/AnalyticsEntryPoint.kt`
- Used in `EngagePulseApp.kt`.

## Key config values
- Hilt plugin version in `gradle/libs.versions.toml` (`hilt`)
- Hilt annotations in ViewModels and Application

## Example injection path
1. `HomeScreen` calls `hiltViewModel()`.
2. Hilt builds `HomeViewModel`.
3. `HomeViewModel` receives `ContentRepository` from `AppModule`.

## Example code (10–30 lines)
From `EngagePulseApplication.kt`:
```kotlin
@HiltAndroidApp
class EngagePulseApplication : Application(), Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
```

## How to test DI
- Run unit tests. If Hilt bindings are missing, tests fail at compile time.
- Instrumented tests create ViewModels using Hilt.

## Common DI errors
- Missing `@HiltAndroidApp` on Application.
- Missing bindings in `AppModule`.
- EntryPoint not installed in correct component.

## How to debug DI issues
- Check generated Hilt error messages in build output.
- Verify module provides required types.
- Use `./gradlew assembleDebug` to surface compile-time errors.

## Integration points
- DI provides network, database, WorkManager, Firebase, analytics.
