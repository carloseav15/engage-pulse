# EngagePulse

EngagePulse is a ReachMobi‑aligned portfolio app for content feeds at scale: offline‑first paging, favorites, A/B feature flags, and analytics‑minded UX. It’s designed to demonstrate product thinking around retention, experimentation, and crash‑safe UI on mobile.

## What the app does
- Scalable content feed (paging)
- Offline‑first cache that remains useful in airplane mode after a successful load
- Favorites stored locally and instantly reflected in UI
- A/B experiment that changes the favorite CTA label (Save vs Like)
- Basic analytics abstraction with key engagement events

## Tech stack
- Kotlin + Jetpack Compose
- MVVM (ViewModel + StateFlow)
- Paging 3 + Room (offline cache)
- Retrofit + OkHttp (network)
- The Guardian Open Platform (news data)
- DataStore (experiment assignment)
- Hilt (app DI scaffolding, minimal usage)

## Docs
- `docs/00-overview.md`
- `docs/01-architecture.md`
- `docs/02-compose-ui.md`
- `docs/03-data-offline-paging.md`
- `docs/04-di-hilt.md`
- `docs/05-firebase-stack.md`
- `docs/06-experiments-analytics.md`
- `docs/07-quality-ci-testing.md`
- `docs/08-performance.md`
- `docs/09-glossary.md`
- `docs/10-setup-troubleshooting.md`
- `docs/11-core-architecture-basics.md`
- `docs/12-compose-state-management.md`
- `docs/13-di-hilt-explained.md`
- `docs/14-remote-config-guide.md`
- `docs/15-crashlytics-debugging.md`
- `docs/16-firebase-messaging-explained.md`
- `docs/17-github-actions-explained.md`
- `docs/18-testing-system-explained.md`
- `docs/19-ksp-kapt-explained.md`
- `docs/20-runtime-flow.md`
- `docs/EXPLICACION.md`

## Learning Path
1. `docs/00-overview.md`
2. `docs/01-architecture.md`
3. `docs/02-compose-ui.md`
4. `docs/03-data-offline-paging.md`
5. `docs/04-di-hilt.md`
6. `docs/05-firebase-stack.md`
7. `docs/06-experiments-analytics.md`
8. `docs/07-quality-ci-testing.md`
9. `docs/08-performance.md`
10. `docs/10-setup-troubleshooting.md`
11. `docs/11-core-architecture-basics.md`
12. `docs/12-compose-state-management.md`
13. `docs/13-di-hilt-explained.md`
14. `docs/14-remote-config-guide.md`
15. `docs/15-crashlytics-debugging.md`
16. `docs/16-firebase-messaging-explained.md`
17. `docs/17-github-actions-explained.md`
18. `docs/18-testing-system-explained.md`
19. `docs/19-ksp-kapt-explained.md`
20. `docs/20-runtime-flow.md`

## How to run locally (short)
- Set `GUARDIAN_API_KEY` in `local.properties` or env var.
- Copy `app/google-services.json.template` to `app/google-services.json`.
- Run `./gradlew assembleDebug`.

## How to configure Firebase
- See `docs/05-firebase-stack.md`.

## How to configure secrets
- See `docs/10-setup-troubleshooting.md` and `README.md` → “Secrets Setup”.

## How to test features
- See `docs/07-quality-ci-testing.md`.

## How to debug common problems
- See `docs/10-setup-troubleshooting.md`.

## Quality & Reliability
- CI gates: `./gradlew clean assembleDebug test lintDebug ktlintCheck` on PRs.
- Crash/ANR: Crashlytics enabled only for release builds; disabled in debug by default.
- Structured logging: `AppLogger` + `CrashReporter` for non-fatal network/paging/sync failures.
- Tests: unit tests + Room DAO instrumented tests + Compose UI smoke test.
- Baseline profile: run `./gradlew :baselineprofile:connectedAndroidTest` on a device/emulator to generate; then build release to package it.
- Startup metric: debug-only log for first content render (tag: `Startup`).

## Architecture overview
- MVVM UI state via sealed classes
- Repository pattern (domain interface + data implementations)
- Offline‑first flow: network → cache → UI paging from DB
- UI is crash‑safe: avoids !! and renders loading/empty/error states

## Offline‑first behavior
- On first launch, the app fetches content from The Guardian Open Platform and stores it in Room.
- Paging reads from Room (`PagingSource`) so the feed renders even when offline.
- Favorites are stored as a local flag and preserved during refresh.

## A/B experiment system
- `ExperimentManager` assigns a deterministic Variant A/B based on a stored UUID in DataStore.
- Variant A shows **Save**; Variant B shows **Like**.
- Exposure is logged once per user.
- Result metric linking: home favorite experiment measures `favorite_toggle` from the home feed.
- Kill switch: Remote Config or local DataStore flag disables experiments (rollback).
- Lifecycle: ASSIGNED → EXPOSED → MEASURED → DISABLED.

## Monetization architecture
- Entitlements stored in DataStore (premium boolean).
- Billing abstraction with a FakeBillingClient for debug/tests.
- Premium gating:
  - Sponsored cards hidden for premium.
  - Premium upsell hidden once premium is active.
- Paywall UX disables actions when premium is active or busy.
- Conversion tracking via `conversion_event` for start trial + restore.

## Monetization differentiation
- Premium tiering: Monthly ($4.99) and Annual ($39.99) with “best value” highlight.
- Subscription model: free brief + sponsored cards → premium removes sponsorship and unlocks sync/alerts.
- Sponsored content UX: labeled, limited density, and framed as supporting the free experience.

## Retention loops
- Daily brief notifications (time chosen in preferences).
- Smart daily brief copy references the most recently read story when available.
- Save reminders: a lightweight notification scheduled after a user favorites a story (respecting notification opt‑in).
- Reading streak: streak count increases for consecutive days with a read; surfaced in the Home header.
- Continue reading: recent item is shown only if opened within the last 48 hours.

## Personalization model
The “For You” feed uses an on‑device scoring model (SQLite ordering) that combines:
- Interaction score: favorites (+100) and unread items (+15).
- Topic affinity: per‑section weights from onboarding + behavior (favorites/read).
- Recency boost: +30 (≤6h), +15 (≤24h), +5 (≤72h) based on `publishedAt`.
- Tie‑break: newest `publishedAt`.

## UX differentiation
- For You vs Latest segmented control to clarify personalization vs recency.
- Immersive reading mode toggle hides chrome for distraction‑free reading.
- Smart collections row (Saved, Collections, History) for quick jumps.
- Contextual actions: “More in {section}” chip on article detail.
- Advanced empty/error states with next‑step CTAs (notifications, collections).
- Micro‑interactions via animated visibility and content size transitions.

## Product differentiation
- Share attribution stub: share links include UTM params + referral code.
- Referral structure: each user gets a lightweight referral code stored locally.
- Growth hook: “Invite a teammate” entry point from Home.
- Product identity: “EngagePulse Brief” tone across onboarding + home.

## Technical differentiation
- Modularization start: `core-observability` library hosts logging + crash reporting.
- Feature entry points are flag‑ready via Remote Config + experiments.
- Build optimization: Gradle build cache + incremental kapt enabled.

## Product hardening
- Cache policy: 24h TTL for feed refresh; manual refresh on section change.
- Freshness model: `lastUpdatedAt` tracked per item; stale items rehydrate from network.
- Offline reconciliation: local favorites/collections update immediately; sync retries are deferred and logged.
- Conflict strategy: last-write-wins for favorites and collection items.

## Analytics events tracked
All events go through a validated analytics pipeline (schema + required params). Core events:
- `screen_view` (screen_name)
- `content_impression` (screen_name, count, section)
- `content_open` (content_id, source_screen)
- `favorite_toggle` (content_id, is_favorite, source_screen)
- `collection_add` (content_id, collection_id)
- `experiment_exposure` (experiment_id, variant)
- `conversion_event` (conversion_type, screen_name)

KPIs mapped to events:
- Activation: first `content_open` after `screen_view` on home
- Engagement: impressions → opens conversion
- Retention: repeat `content_open` + favorites per user
- Monetization intent: `conversion_event` rate

## Crash‑safe considerations
- All screens handle loading/empty/error states explicitly.
- Repository calls are wrapped in `runCatching` and null‑checked before use.
- UI avoids `!!`, and screens degrade gracefully if content is missing.

## How to run
1. Open the project in Android Studio.
2. Sync Gradle.
3. Add your Guardian API key to `local.properties`:
   - `GUARDIAN_API_KEY=your_key_here`
4. Copy `app/google-services.json.template` to `app/google-services.json` and replace the placeholder values with your Firebase project settings (keep this file out of git).
5. In Firebase Console, enable:
   - Authentication → Anonymous
   - Firestore Database (for collections/favorites sync)
6. Run `./gradlew assembleDebug` or click Run in Android Studio.
7. Launch on an emulator/device.

## Firebase emulators (local dev + tests)
If you want Firestore sync tests to run locally, start Firebase emulators:
1. Install Firebase CLI: `npm i -g firebase-tools`
2. In the project root, initialize emulators (Auth + Firestore):
   - `firebase init emulators`
3. Start emulators:
   - `firebase emulators:start --only auth,firestore`

The `FirestoreSyncTest` will automatically skip if emulators are not running.

## Project tour
- `app/src/main/java/com/example/engagepulse/ui/` — Compose screens, navigation, UI state
- `app/src/main/java/com/example/engagepulse/ui/state/` — ViewModels and UI state models
- `app/src/main/java/com/example/engagepulse/data/` — data layer (remote/local/repository)
- `app/src/main/java/com/example/engagepulse/domain/` — domain models + repository interface
- `app/src/main/java/com/example/engagepulse/data/experiment/` — experiment system
- `app/src/main/java/com/example/engagepulse/analytics/` — analytics abstraction
- `app/src/main/java/com/example/engagepulse/di/` — Service locator + (minimal) Hilt module

## Known trade‑offs / next improvements
- Replace local experiments with remote config/experimentation (e.g., Firebase Remote Config, Optimizely).
- Send analytics to a real pipeline (Segment, Firebase, Amplitude).
- Add remote‑mediator for incremental sync and advanced cache invalidation.
- Implement deep links + share attribution.
- Add billing/ads and a basic subscription gate for premium content.

## Publish Checklist
- Setup
  - Android Studio (2024.2+ recommended)
  - JDK 17
  - Gradle (via wrapper)
- API keys
  - Add `GUARDIAN_API_KEY` to `local.properties` or `~/.gradle/gradle.properties`
- Firebase
  - Download `google-services.json` from Firebase Console
  - Save it to `app/google-services.json` (do not commit this file)
- Build
  - `./gradlew clean assembleDebug`
- Tests & checks
  - `./gradlew test`
  - `./gradlew lintDebug`
  - `./gradlew ktlintCheck`
- CI workflow summary
  - CI should run `clean assembleDebug test lintDebug ktlintCheck` on pull requests

## Secrets Setup
- Local development
  - `local.properties`:
    - `GUARDIAN_API_KEY=your_key_here`
  - or environment variable:
    - `export GUARDIAN_API_KEY=your_key_here`
- Without secrets
  - The app will build, but the content feed will fail to load and surface an error until a valid Guardian API key is provided.
## Documentación
- Consulta la explicación completa en `docs/EXPLICACION.md`.
