# Remote Config Guide

This doc explains `RemoteConfigManager` and each key used in this app.

## Where it is implemented
- `app/src/main/java/com/example/engagepulse/data/experiment/RemoteConfigManager.kt`

## Core flow
1. App starts → `RemoteConfigManager.initialize()`.
2. Defaults are set.
3. `fetchAndActivate()` runs.
4. Flags update in `flagsFlow`.

## Key table
| KEY | TYPE | DEFAULT | PURPOSE | SAFE FALLBACK |
|---|---|---|---|---|
| KEY_EXPERIMENTS_ENABLED | Boolean | true | Enables experiment system | true (no crash, only affects experiments) |
| KEY_EXPERIMENTS_KILL_SWITCH | Boolean | false | Disables experiments | false (keeps experiments off only if explicitly set) |
| KEY_HOME_ROLLOUT_PERCENT | Int | 100 | % of users in experiment | 100 (safe for test/demo) |
| KEY_SHOW_SPONSORED | Boolean | true | Show sponsored cards | true (UI remains consistent) |
| KEY_FEED_DENSITY | String | "standard" | Feed spacing style | "standard" (safe default) |

## KEY_EXPERIMENTS_ENABLED
- **Controls**: Whether experiments run at all.
- **Values**: `true` or `false`.
- **Default**: `true`.
- **Why safe**: Experiments are optional. Default true shows expected demo behavior.
- **Read in code**: `RemoteConfigManager.updateFlags()`.
- **Test**: Set to false and verify experiment label stays default.
- **If Remote Config fails**: defaults are used.
- **Debug**: log `flagsFlow` in ViewModel.

## KEY_EXPERIMENTS_KILL_SWITCH
- **Controls**: Forces experiments off.
- **Values**: `true` or `false`.
- **Default**: `false`.
- **Why safe**: Avoids disabling experiments accidentally.
- **Read in code**: `ExperimentManager.isKillSwitchEnabled()`.
- **Test**: Set to true and verify variant assignment stops.
- **If Remote Config fails**: defaults are used.
- **Debug**: log `flagsFlow` and experiment lifecycle.

## KEY_HOME_ROLLOUT_PERCENT
- **Controls**: % of users in home experiment.
- **Values**: `0` to `100`.
- **Default**: `100`.
- **Why safe**: In demo, everyone can see experiment.
- **Read in code**: `ExperimentManager.isEligible()`.
- **Test**: Set to `0` and confirm no exposure events.
- **If Remote Config fails**: defaults are used.
- **Debug**: log `homeExperimentRolloutPercent`.

## KEY_SHOW_SPONSORED
- **Controls**: show or hide sponsored cards.
- **Values**: `true` or `false`.
- **Default**: `true`.
- **Why safe**: UI expects sponsored cards.
- **Read in code**: `HomeViewModel` reads `RemoteConfigFlags`.
- **Test**: Set to false and confirm sponsored cards disappear.
- **If Remote Config fails**: defaults are used.
- **Debug**: inspect `flagsFlow` value.

## KEY_FEED_DENSITY
- **Controls**: feed spacing (`compact` or `standard`).
- **Values**: `"compact"` or `"standard"`.
- **Default**: `"standard"`.
- **Why safe**: standard spacing is readable.
- **Read in code**: `RemoteConfigManager.parseDensity()`.
- **Test**: Set to `compact` and check card spacing.
- **If Remote Config fails**: defaults are used.
- **Debug**: log `feedCardDensity`.

## What happens if Remote Config fails
- Defaults are applied.
- UI should still work.

## How to debug Remote Config
- Add logs in `RemoteConfigManager.updateFlags()`.
- Use Firebase Console to verify key values.
