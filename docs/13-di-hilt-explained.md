# DI and Hilt Explained

This doc explains dependency injection in this repo using real files.

## What DI is
Dependency Injection (DI) means objects are created outside of the classes that use them.

## Why DI exists
- Reduces manual wiring
- Makes testing easier
- Centralizes configuration

## What Hilt is
Hilt is Google’s DI framework for Android. It builds the dependency graph at compile time.

## What a Hilt Module is
A Hilt module tells Hilt how to build objects.

**Module in this repo**:
- `app/src/main/java/com/example/engagepulse/di/AppModule.kt`

## What @Provides does
`@Provides` tells Hilt how to construct a dependency.

Example (real code, 10–30 lines):
```kotlin
@Provides
@Singleton
fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
    val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    return Retrofit.Builder()
        .baseUrl("https://content.guardianapis.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
}
```

## What @Binds does
This project does not currently use `@Binds`. If added, it would map an interface to an implementation.

## Scopes
- `@Singleton` is used for shared instances.
- Scope is defined in `AppModule`.

## SingletonComponent
`@InstallIn(SingletonComponent::class)` means these dependencies live for the whole app.

## ViewModel injection
ViewModels use Hilt with `@HiltViewModel` and constructor injection.
See:
- `app/src/main/java/com/example/engagepulse/ui/state/HomeViewModel.kt`

## Worker injection
WorkManager uses Hilt via `HiltWorkerFactory`.
See:
- `app/src/main/java/com/example/engagepulse/EngagePulseApplication.kt`

## Widget injection
Widgets are created by the system. Use EntryPoints:
- EntryPoint: `app/src/main/java/com/example/engagepulse/di/WidgetEntryPoint.kt`
- Usage: `app/src/main/java/com/example/engagepulse/widgets/RecentContentWidgetProvider.kt`

## EntryPoints
EntryPoints let you access DI when constructors are not controlled by Hilt.
Used in:
- `EngagePulseApp.kt` for analytics
- `RecentContentWidgetProvider.kt` for widget dependencies

## Dependency graph (simple view)
```
AppModule
  -> Retrofit
  -> GuardianApi
  -> ContentRepository
  -> HomeViewModel
  -> HomeScreen
```

## How to debug DI issues
- Build the app. Hilt errors appear at compile time.
- Check that every interface has a binding in `AppModule`.
