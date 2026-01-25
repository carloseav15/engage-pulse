# Experiments and Analytics

## Experiment lifecycle
- ASSIGNED → EXPOSED → MEASURED → DISABLED
- Implemented in `app/src/main/java/com/example/engagepulse/data/experiment/ExperimentManager.kt`

## Assignment
- Uses a stable user ID from DataStore.
- `ExperimentManager.assignVariant()` decides A/B based on rollout percent.

## Exposure
- Exposure is logged once per user.
- See `ExperimentManager.logExposure()`.

## Measurement
- Analytics events link to the experiment ID.
- See `AnalyticsPipeline` in `app/src/main/java/com/example/engagepulse/analytics/AnalyticsPipeline.kt`.

## Kill switch and rollback
- `RemoteConfigFlags.experimentsKillSwitch` disables experiments.
- `RemoteConfigManager` feeds flags to `ExperimentManager`.

## Feature flags vs experiments
- Feature flags change UI behavior.
- Experiments record exposure and measurement events.

## Analytics schema
- Defined in `app/src/main/java/com/example/engagepulse/analytics/AnalyticsSchema.kt`.
- Event names in `app/src/main/java/com/example/engagepulse/analytics/AnalyticsEvents.kt`.

## KPI mapping
See `README.md` section “Analytics events tracked”.

## Example flow
1. Home screen reads flags from `RemoteConfigManager`.
2. `ExperimentManager` assigns variant A/B.
3. User sees UI change (e.g., Save vs Like).
4. `AnalyticsPipeline` logs `experiment_exposure`.
5. `favorite_toggle` event includes experiment ID.

## How to simulate experiments locally
- Use default flags in `RemoteConfigManager.defaultFlags()`.
- Set `homeExperimentRolloutPercent = 100`.

## How to test exposure logging
- Run app and open Home screen.
- Check Logcat for analytics events if using `LogcatAnalyticsTracker`.

## How to debug experiment bugs
- Inspect `ExperimentManager` state in debugger.
- Verify `RemoteConfigFlags` values.

## Example code (10–30 lines)
From `ExperimentManager.kt`:
```kotlin
val definition = homeExperimentDefinition
if (!isEligible(flags)) return Variant.A
val assigned = assignVariant(definition, userId, flags.homeExperimentRolloutPercent)
if (assigned != null) {
    logExposure(definition, assigned)
}
```
