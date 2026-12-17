# Engage Pulse · Android news reader

I built Engage Pulse in January 2026. It was my first Android project developed with AI from start to finish. I wanted to see how a news feed could keep working when the network dropped and preserve a reader’s choices when it came back.

## How the feed works

The Compose UI reads from Room. Paging 3 requests more results through a [RemoteMediator](app/src/main/java/com/example/engagepulse/data/repository/ContentRemoteMediator.kt). When a response arrives, the mediator looks up favorites and reading history, then updates the feed and pagination keys in a database transaction. Previously loaded items remain available without a fresh network response.

This is a sample app. Offline access covers cached feed data. Opening an external article may still require a connection.

- [Unit tests](app/src/test/java/com/example/engagepulse) cover mapping, feed state, experiments and preferences.
- [Android tests](app/src/androidTest/java/com/example/engagepulse) cover the database and UI and require a device or emulator.
- [My engineering portfolio](https://www.carlos-arancibia.com/about) includes more examples of how I work with AI coding agents.

## What this project demonstrates
- Offline-first paging backed by a local database
- Favorites with instant local persistence
- Experiment toggles with deterministic assignment
- Analytics event abstraction for consistent tracking

## Architecture overview
- MVVM UI state with sealed UI models
- Repository pattern with data-source separation
- Offline-first flow: network → cache → UI
- Modular-friendly structure (feature + core libraries)

## Tech stack
- Kotlin, Coroutines, Flow
- Jetpack Compose, Navigation
- Room, Paging 3
- Retrofit, OkHttp
- DataStore
- Dependency injection with Hilt (minimal usage)

## How to run locally
1. Open the project in Android Studio.
2. Sync Gradle.
3. Add your API key to `local.properties`:
   - `GUARDIAN_API_KEY=your_key_here`
4. Copy the Firebase template:
   - `app/google-services.json.template` → `app/google-services.json`
5. Build and run:
   - `./gradlew assembleDebug`

## Firebase setup instructions
1. Create a Firebase project for this app.
2. Add an Android app with package `com.example.engagepulse`.
3. Download `google-services.json` and place it at `app/google-services.json`.
4. Enable the services you plan to use (for example: Authentication, Firestore, Remote Config, Crashlytics, Messaging).

## API key setup instructions
- Local development:
  - `local.properties`:
    - `GUARDIAN_API_KEY=your_key_here`
  - or environment variable:
    - `export GUARDIAN_API_KEY=your_key_here`

## Build and test commands
- Build debug: `./gradlew assembleDebug`
- Unit tests: `./gradlew test`
- Lint: `./gradlew lintDebug`
- Static checks: `./gradlew ktlintCheck`

## Release Checklist
- Run build and test commands (`./gradlew assembleDebug`, `./gradlew test`, `./gradlew lintDebug`, `./gradlew ktlintCheck`).
- Verify CI status checks are green for the main branch.
- Confirm secrets are not tracked (no `app/google-services.json`, `local.properties`, `.env`, keystores, or service accounts in git).
- Verify templates are in place (`app/google-services.json.template`).
- Verify docs links and the `docs/` index are accurate.
- Verify Firebase setup instructions are correct and complete.

## Docs reference
- Start here: `docs/00-overview.md`
- Architecture: `docs/01-architecture.md`
- Setup & troubleshooting: `docs/10-setup-troubleshooting.md`
- Firebase stack: `docs/05-firebase-stack.md`
- Full index: `docs/`

## Roadmap
- Expand modularization and feature boundaries
- Add deeper offline sync and conflict handling
- Increase test coverage for edge cases
- Add richer instrumentation and performance tracing
