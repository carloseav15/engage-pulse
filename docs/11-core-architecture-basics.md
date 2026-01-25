# Core Architecture Basics

This doc explains how the main architecture pieces work in this project, using real files.

## MVVM (Model–View–ViewModel)
**What it is**: A structure where UI reads state from a ViewModel, and the ViewModel asks a repository for data.

**Why used here**: It keeps UI simple and puts logic in ViewModels.

### Diagram (ASCII)
```
UI (Compose) -> ViewModel -> Repository -> Room/Network
     ^             |                        |
     |             +----- StateFlow --------+
     +----------- UI collects state --------+
```

## ViewModel
**What it is**: A class that holds UI state and handles user actions.

**Where it lives**:
- `app/src/main/java/com/example/engagepulse/ui/state/HomeViewModel.kt`
- `app/src/main/java/com/example/engagepulse/ui/state/DetailViewModel.kt`

**Example (real code)**
From `HomeViewModel.kt` (simplified, 10–30 lines):
```kotlin
class HomeViewModel @Inject constructor(
    private val contentRepository: ContentRepository,
    private val analytics: AnalyticsPipeline,
) : ViewModel() {
    val feed = contentRepository.observeFeed(section = null, query = null)
        .cachedIn(viewModelScope)

    fun onOpenDetail(id: String) {
        analytics.trackContentOpen(id, source = "home")
    }
}
```

## Repository
**What it is**: A class that decides where data comes from.

**Where it lives**:
- `app/src/main/java/com/example/engagepulse/data/repository/CachedContentRepository.kt`

**Why used here**:
- Combines network, Room, and paging in one place.

## DAO (Data Access Object)
**What it is**: Room interface for SQL queries.

**Where it lives**:
- `app/src/main/java/com/example/engagepulse/data/local/ContentDao.kt`

**Example (real code)**
From `ContentDao.kt` (simplified):
```kotlin
@Dao
interface ContentDao {
    @Query("SELECT * FROM content_items ORDER BY publishedAt DESC")
    fun pagingSource(): PagingSource<Int, ContentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ContentEntity>)
}
```

## StateFlow
**What it is**: A Kotlin stream that always has a current value.

**Why used here**:
- UI can react to updates without manual callbacks.

**Where it is used**:
- ViewModels in `app/src/main/java/com/example/engagepulse/ui/state/`

## How data moves (step-by-step)
1. `HomeScreen` asks `HomeViewModel` for feed data.
2. `HomeViewModel` calls `CachedContentRepository.observeFeed()`.
3. Repository uses Paging + Room + RemoteMediator.
4. Room emits data updates.
5. UI collects and displays items.

## Why this structure exists
- Keeps UI free of data logic.
- Makes data sources easy to swap.
- Supports testing and offline use.
