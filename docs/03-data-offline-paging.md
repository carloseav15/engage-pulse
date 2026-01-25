# Data, Offline Cache, and Paging

## What it is
This app uses Room for local storage and Paging 3 for endless scrolling. A `RemoteMediator` syncs network data into the database.

## Why this project uses it
- Offline support
- Fast scrolling
- Efficient network usage

## Where it is configured
- Room DB and DAOs: `app/src/main/java/com/example/engagepulse/data/local/`
- Paging: `app/src/main/java/com/example/engagepulse/data/repository/`
- Network API: `app/src/main/java/com/example/engagepulse/data/remote/`

## Entities
- `ContentEntity` in `app/src/main/java/com/example/engagepulse/data/local/ContentEntity.kt`
- `FavoriteEntity` in `app/src/main/java/com/example/engagepulse/data/local/FavoriteEntity.kt`
- `CollectionEntity` in `app/src/main/java/com/example/engagepulse/data/local/CollectionEntity.kt`

## DAO
- `ContentDao` in `app/src/main/java/com/example/engagepulse/data/local/ContentDao.kt`
- `FavoriteDao` in `app/src/main/java/com/example/engagepulse/data/local/FavoriteDao.kt`
- `CollectionDao` in `app/src/main/java/com/example/engagepulse/data/local/CollectionDao.kt`

## Database config
- `ContentDatabase` in `app/src/main/java/com/example/engagepulse/data/local/ContentDatabase.kt`

## RemoteMediator
- `ContentRemoteMediator` in `app/src/main/java/com/example/engagepulse/data/repository/ContentRemoteMediator.kt`
- This class decides when to fetch, writes results to Room, and handles paging keys.

## PagingSource
- `ContentDao.pagingSource()` (Room)
- `RemoteContentPagingSource` for direct network search: `app/src/main/java/com/example/engagepulse/data/repository/RemoteContentPagingSource.kt`

## Cache strategy
- Cache TTL is 24 hours.
- `CachedContentRepository.isCacheFresh()` compares `lastUpdatedAt` to current time.
- `refresh(force)` fetches from network if cache is stale.

## Key configs to inspect
- Page size and prefetch distance in `CachedContentRepository.observeFeed()`
- TTL in `CachedContentRepository` (`cacheTtlMillis`)

## Data flow example
1. UI calls `observeFeed()` in `CachedContentRepository`.
2. Paging uses `ContentRemoteMediator` to fetch API results and write to DB.
3. Room emits paging data to UI.

## Example code (10–30 lines)
From `CachedContentRepository.observeFeed()`:
```kotlin
return Pager(
    config = PagingConfig(
        pageSize = 20,
        initialLoadSize = 20,
        prefetchDistance = 5,
        enablePlaceholders = false,
    ),
    remoteMediator = ContentRemoteMediator(database, api, section, query, streamKey, crashReporter),
    pagingSourceFactory = { dao.pagingSource() },
).flow
```

## How to test offline mode
1. Launch app and let content load.
2. Turn on airplane mode.
3. Scroll the feed. It should still show cached items.

## How to simulate cache corruption
- Use Android Studio Database Inspector.
- Delete or edit rows in `content_items` table.
- Restart app and verify fallback behavior.

## How to debug paging issues
- Add logs in `ContentRemoteMediator.load()`.
- Check paging exceptions in Logcat.
- Verify DB table row count and paging keys.

## Common failure points
- Missing Guardian API key → network fetch fails.
- RemoteMediator not writing to DB → empty feed.
- Paging key mismatch → repeated loads.
