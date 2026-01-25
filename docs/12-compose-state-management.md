# Compose State Management

This doc explains how state moves from ViewModels to UI in this project.

## Compose state
Compose renders UI based on state values. When state changes, Compose recomposes.

## remember / rememberSaveable
- `remember` stores a value during recomposition.
- `rememberSaveable` also survives process recreation.

This project mostly keeps state in ViewModels instead of Composables.

## StateFlow + collectAsState
ViewModels expose `StateFlow`. Screens collect it using `collectAsState()`.

Example from `HomeScreen.kt` (simplified):
```kotlin
val uiState by viewModel.state.collectAsState()
val pagingItems = viewModel.pagedItems.collectAsLazyPagingItems()
HomeContent(state = uiState, pagingItems = pagingItems)
```

## UI state models
UI state data classes live in:
- `app/src/main/java/com/example/engagepulse/ui/state/FeedUiState.kt`
- `app/src/main/java/com/example/engagepulse/ui/state/HomeUiState.kt`

These models describe what the UI needs to render.

## Recomposition
When `uiState` changes, Compose re-runs the Composable functions that read it.
This updates UI without manual view updates.

## One-way data flow
1. UI reads state from ViewModel.
2. UI sends user actions back to ViewModel.
3. ViewModel updates state.
4. UI updates automatically.

## Example flow (real files)
- UI: `app/src/main/java/com/example/engagepulse/ui/screens/HomeScreen.kt`
- ViewModel: `app/src/main/java/com/example/engagepulse/ui/state/HomeViewModel.kt`

## How to debug
- Add logging in ViewModel when state changes.
- Use `Compose Layout Inspector`.
- Check for recomposition loops by adding temporary logs.
