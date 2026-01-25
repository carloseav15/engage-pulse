# GitHub Actions CI Explained

## What GitHub Actions is
GitHub Actions runs automation in the cloud when you push code.

## What CI is
Continuous Integration means every change is built and tested automatically.

## Workflow in this repo
- File: `.github/workflows/android.yml`
- Name: `Android CI`

## What triggers it
- Push to `main`
- Pull request to `main`
- Manual run (`workflow_dispatch`)

## Where it runs
- GitHub-hosted runner (`ubuntu-latest`)

## Does it run locally?
- No. It runs in the cloud.
- You can simulate by running the same Gradle tasks locally.

## Step-by-step pipeline (unit-and-lint job)
1. Checkout code
2. Install JDK 17
3. Install Android SDK
4. Run `./gradlew clean assembleDebug test lintDebug ktlintCheck`

## Instrumented tests
- A second job runs on manual trigger only.
- Uses `reactivecircus/android-emulator-runner`.
- Runs `./gradlew connectedDebugAndroidTest`.

## How Gradle runs in CI
- Gradle wrapper downloads dependencies.
- Build cache speeds up repeats.

## Caching
- `actions/setup-java` enables Gradle cache.
- Speeds up builds but can hide stale issues.

## Secrets
- Secrets should be stored in GitHub Secrets.
- This repo does not require secrets for unit/lint.

## How failures are reported
- Job logs show failed task and stack trace.
- PR checks are marked failed.

## How to debug CI failures
1. Re-run the failed job.
2. Run the same Gradle task locally.
3. Compare versions of JDK and SDK.
