# Performance

## Baseline profiles
### What it is
Baseline profiles pre-compile hot code paths to improve startup and scroll.

### Where they live
- Module: `baselineprofile/`
- Generator: `baselineprofile/src/main/java/com/example/engagepulse/baselineprofile/BaselineProfileGenerator.kt`

### How to generate
- Run on a device/emulator:
  - `./gradlew :baselineprofile:connectedAndroidTest`
- Then build release to package the profile.

## Profile installer
- Dependency in `app/build.gradle.kts`: `libs.androidx.profileinstaller`

## Startup metrics
- Startup timer: `app/src/main/java/com/example/engagepulse/observability/StartupTimer.kt`
- Logged in `EngagePulseApplication` and `HomeScreen`.

## Macrobenchmark
- Uses `androidx.benchmark.macro` (see `baselineprofile` module dependencies).

## How to detect jank
- Use Android Studio Profiler.
- Inspect long frames while scrolling the feed.

## How to profile
- Android Studio → Profiler → CPU/Memory/Network.
- Use `adb shell dumpsys gfxinfo` for frame stats.

## Practical tips in this app
- Keep Paging page size small (`pageSize = 20`).
- Avoid heavy work in Composables.
- Use Room + Paging to avoid large in-memory lists.
