# Compose UI

## What it is
Jetpack Compose is Android’s modern UI toolkit. UI is written in Kotlin functions called Composables.

## Why this project uses it
Compose makes UI state updates simple and predictable with `StateFlow` and `collectAsState()`.

## Where it is configured
- `app/build.gradle.kts` → `buildFeatures { compose = true }`
- Compose dependencies in `app/build.gradle.kts`

## What files to inspect
- Root UI: `app/src/main/java/com/example/engagepulse/ui/EngagePulseApp.kt`
- Screens: `app/src/main/java/com/example/engagepulse/ui/screens/`
- Components: `app/src/main/java/com/example/engagepulse/ui/components/`
- Navigation: `app/src/main/java/com/example/engagepulse/ui/navigation/`
- Theme: `app/src/main/java/com/example/engagepulse/ui/theme/`

## Key config values
- Compose compiler plugin version in `gradle/libs.versions.toml` (`kotlin` + `composeBom`)
- Material3 dependency: `libs.androidx.compose.material3`

## Navigation Compose
Navigation is defined in `EngagePulseNavGraph.kt`. Routes live in `EngagePulseDestinations.kt`.

## State management
ViewModels expose `StateFlow`. Screens collect it.

Example (from `HomeScreen.kt`):
```kotlin
val uiState by viewModel.state.collectAsState()
val pagingItems = viewModel.pagedItems.collectAsLazyPagingItems()
HomeContent(
    state = uiState,
    pagingItems = pagingItems,
    onOpenDetail = onOpenDetail,
)
```

## UI state models
Look at `app/src/main/java/com/example/engagepulse/ui/state/` for data classes and sealed states.
Example: `FeedUiState.kt` and `HomeUiState.kt`.

## Accessibility usage
- Buttons and text use Material3 components.
- For custom elements, ensure `contentDescription` is provided where needed.
- Inspect `HomeScreen.kt` and `DetailScreen.kt` for clickable elements.

## Where themes are defined
- `Theme.kt`, `Type.kt`, `Color.kt`, `Shape.kt` in `app/src/main/java/com/example/engagepulse/ui/theme/`
- `themes.xml` for the Android theme shell: `app/src/main/res/values/themes.xml`

## How previews work
No `@Preview` functions are defined yet. To add one:
- Create a Composable annotated with `@Preview` in a screen or component file.
- Provide sample state data manually.

## How recomposition works here
- When a `StateFlow` emits, Compose recomposes affected Composables.
- Avoid heavy work inside Composables. Use ViewModels and repositories for data.

## How to test UI manually
- Run the app.
- Navigate through routes: Home, Detail, Favorites, History, Collections, Search, Premium.
- Toggle favorites and verify UI updates immediately.

## How to verify it works
- UI should update when paging loads new data.
- Errors should render visible error states instead of crashing.

## Common failure points
- Missing Guardian API key → feed errors.
- Navigation route mismatch → blank screen.
- Null data in UI state → crashes (should be guarded).

## How to debug
- Use Android Studio Layout Inspector.
- Use `Compose` preview (if added) to isolate UI components.
- Add logs inside ViewModel to verify state changes.

## Integration with other parts
Compose screens depend on:
- ViewModels (Hilt injection)
- Repositories (data flow)
- Navigation (route changes)
