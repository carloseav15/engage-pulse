# Remote Config Guide

This doc explains how Remote Config is wired in the app, the canonical defaults, and how to test changes safely.

## Where it is implemented
- `app/src/main/java/com/example/engagepulse/data/experiment/RemoteConfigManager.kt`
- `app/src/main/java/com/example/engagepulse/data/experiment/ExperimentManager.kt`
- `app/src/main/java/com/example/engagepulse/ui/screens/HomeScreen.kt`

## Core flow
1. App starts → `RemoteConfigManager.initialize()`.
2. Client defaults are registered via `setDefaultsAsync()`.
3. `fetchAndActivate()` runs.
4. Flags update in `flagsFlow` and drive UI/experiments.

## Template defaults vs client fallback defaults
- **Template defaults** live in `remoteconfig.template.json`. They are the canonical values applied server-side when a parameter is missing.
- **Client fallback defaults** live in `RemoteConfigManager.defaultDefaults()` and `RemoteConfigManager.defaultFlags()`. They are used **before** the first successful fetch/activate and when fetch fails.
- **Rule**: Keep both in sync so UI/experiments behave consistently whether Remote Config is available or not.

## Remote Config key inventory
| KEY | TYPE | DEFAULT | PURPOSE | WHERE USED (file paths) | HOW TO TEST | FAILURE MODES |
|---|---|---|---|---|---|---|
| experiments_enabled | Boolean | true | Master switch for experiments | `app/src/main/java/com/example/engagepulse/data/experiment/RemoteConfigManager.kt`, `app/src/main/java/com/example/engagepulse/data/experiment/ExperimentManager.kt` | Set false in console, confirm variants always A | If fetch fails, defaults apply and experiments remain enabled |
| experiments_kill_switch | Boolean | false | Global kill switch for experiments | `app/src/main/java/com/example/engagepulse/data/experiment/RemoteConfigManager.kt`, `app/src/main/java/com/example/engagepulse/data/experiment/ExperimentManager.kt` | Set true, verify experiment lifecycle becomes DISABLED | If fetch fails, defaults keep kill switch off |
| home_variant | String | "" | Override experiment variant (A/B) | `app/src/main/java/com/example/engagepulse/data/experiment/RemoteConfigManager.kt`, `app/src/main/java/com/example/engagepulse/data/experiment/ExperimentManager.kt` | Set to "A" or "B" and confirm assignment | Unknown/empty values are ignored (no override) |
| home_experiment_rollout_percent | Number | 100 | % rollout for home experiment | `app/src/main/java/com/example/engagepulse/data/experiment/RemoteConfigManager.kt`, `app/src/main/java/com/example/engagepulse/data/experiment/ExperimentManager.kt` | Set to 0/50/100 and verify eligibility | Values are clamped 0–100; missing uses default |
| home_experiment_locale_allowlist | String | "" | Optional locale allowlist (CSV) | `app/src/main/java/com/example/engagepulse/data/experiment/RemoteConfigManager.kt`, `app/src/main/java/com/example/engagepulse/data/experiment/ExperimentManager.kt` | Add "en,es" and verify locale gating | Empty list means no locale gating |
| show_sponsored_card | Boolean | false | Toggle sponsored card insertion | `app/src/main/java/com/example/engagepulse/ui/screens/HomeScreen.kt` | Set true and verify cards every 8 items | If fetch fails, default hides sponsored cards |
| show_continue_chip | Boolean | true | Show Continue chip for recent content | `app/src/main/java/com/example/engagepulse/ui/screens/HomeScreen.kt` | Set false and confirm chip hidden | If fetch fails, default shows chip when recent exists |
| enable_search | Boolean | true | Show search entry point | `app/src/main/java/com/example/engagepulse/ui/screens/HomeScreen.kt` | Set false and confirm search box hidden | If fetch fails, default shows search entry |
| feed_card_density | String | "standard" | Feed card density (compact/standard) | `app/src/main/java/com/example/engagepulse/data/experiment/RemoteConfigManager.kt` | Set to "compact" and check feed spacing | Unknown values fallback to standard |
| offline_banner_enabled | Boolean | true | Show offline banner | `app/src/main/java/com/example/engagepulse/ui/screens/HomeScreen.kt` | Set false and go offline to confirm banner hidden | If fetch fails, default shows banner when offline |
| premium_upsell_enabled | Boolean | false | Show premium upsell card | `app/src/main/java/com/example/engagepulse/ui/screens/HomeScreen.kt` | Set true and verify upsell card | If fetch fails, default hides upsell |

## How to test locally
- Use the **Remote Config Inspector** (debug builds only): Home → "Remote Config Inspector".
- Tap **Fetch & Activate** and confirm values update.
- Toggle values in Firebase Console and re-fetch in the app.

## Verify remote fetch/activate
- Confirm `fetchAndActivate()` completes successfully in the Inspector.
- Check the **Last fetch** timestamp updates.

## What happens when fetch fails
- Client fallback defaults are used.
- Experiment assignment and UI remain functional using safe defaults.

## Troubleshooting
- **Values not changing**: Ensure the parameter exists in `remoteconfig.template.json` and re-fetch in the Inspector.
- **Unexpected defaults**: Compare template defaults vs client fallback defaults in `RemoteConfigManager`.
- **Throttled**: Wait before re-fetching or reduce fetch frequency in `RemoteConfigManager`.
